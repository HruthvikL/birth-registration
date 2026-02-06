package digit.service;

import digit.enrichment.BirthApplicationEnrichment;
import digit.kafka.Producer;
import digit.repository.BirthRegistrationRepository;
import digit.validators.BirthApplicationValidator;
import digit.web.models.BirthApplicationSearchCriteria;
import digit.web.models.BirthRegistrationApplication;
import digit.web.models.BirthRegistrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.egov.common.contract.request.RequestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static digit.config.ServiceConstants.SAVE_BT_APPLICATION;
import static digit.config.ServiceConstants.UPDATE_BT_APPLICATION;

/**
 * Core service class for Birth Registration operations.
 * Handles create, search, and update operations for birth registration applications.
 * Orchestrates validation, enrichment, user management, workflow, and persistence.
 *
 * @author DIGIT
 * @version 1.0
 */
@Service
@Slf4j
public class BirthRegistrationService {

    @Autowired
    private BirthApplicationValidator validator;

    @Autowired
    private BirthApplicationEnrichment enrichmentUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private BirthRegistrationRepository birthRegistrationRepository;

    @Autowired
    private Producer producer;

    /**
     * Registers a new birth registration application.
     *
     * Flow:
     * 1. Validates the incoming request (tenantId mandatory check)
     * 2. Enriches application with UUID, application number, audit details
     * 3. Creates/updates father and mother users in User Service
     * 4. Initiates workflow with APPLY action
     * 5. Pushes to Kafka topic for async persistence
     *
     * @param birthRegistrationRequest The request containing birth registration details
     * @return List of created birth registration applications
     */
    public List<BirthRegistrationApplication> registerBtRequest(BirthRegistrationRequest birthRegistrationRequest) {
        // Step 1: Validate mandatory fields
        validator.validateBirthApplication(birthRegistrationRequest);

        // Step 2: Enrich with UUIDs, application number, and audit details
        enrichmentUtil.enrichBirthApplication(birthRegistrationRequest);

        // Step 3: Create or update father/mother users in User Service
        userService.callUserService(birthRegistrationRequest);

        // Step 4: Initiate workflow (status: null -> APPLIED)
        workflowService.updateWorkflowStatus(birthRegistrationRequest);

        // Step 5: Push to Kafka for async persistence by persister service
        producer.push(SAVE_BT_APPLICATION, birthRegistrationRequest);

        return birthRegistrationRequest.getBirthRegistrationApplications();
    }

    /**
     * Searches for birth registration applications based on given criteria.
     *
     * Flow:
     * 1. Queries database with search criteria (tenantId, applicationNumber, status, ids)
     * 2. Enriches results with father/mother user details from User Service
     *
     * @param requestInfo Request metadata containing user info and auth token
     * @param birthApplicationSearchCriteria Search filters (tenantId, applicationNumber, etc.)
     * @return List of matching birth registration applications
     */
    public List<BirthRegistrationApplication> searchBtApplications(RequestInfo requestInfo, BirthApplicationSearchCriteria birthApplicationSearchCriteria) {
        // Query database with search criteria
        List<BirthRegistrationApplication> applications = birthRegistrationRepository.getApplications(birthApplicationSearchCriteria);

        // Return empty list if no results found
        if(CollectionUtils.isEmpty(applications))
            return new ArrayList<>();

        // Enrich each application with father/mother user details from User Service
        applications.forEach(application -> {
            enrichmentUtil.enrichFatherApplicantOnSearch(application);
            enrichmentUtil.enrichMotherApplicantOnSearch(application);
        });

        return applications;
    }

    /**
     * Updates an existing birth registration application.
     * Used primarily for workflow state transitions (APPROVE, REJECT, PAY, etc.).
     *
     * Flow:
     * 1. Validates update request (only tenantId, applicationNumber, workflow required)
     * 2. Validates that the application exists in database
     * 3. Updates audit details (lastModifiedBy, lastModifiedTime)
     * 4. Transitions workflow to new state based on action
     * 5. Pushes to Kafka topic for async persistence
     *
     * @param birthRegistrationRequest The request containing updated application details
     * @return The updated birth registration application
     */
    public BirthRegistrationApplication updateBtApplication(BirthRegistrationRequest birthRegistrationRequest) {
        // Step 1: Validate update request (minimal validation for workflow operations)
        validator.validateUpdateApplication(birthRegistrationRequest);
        
        // Step 2: Validate application exists and retrieve from database
        BirthRegistrationApplication existingApplication = validator.validateApplicationExistence(
                birthRegistrationRequest.getBirthRegistrationApplications().get(0));

        // Copy workflow action from request to existing application
        existingApplication.setWorkflow(birthRegistrationRequest.getBirthRegistrationApplications().get(0).getWorkflow());
        log.info("Updating application: {}", existingApplication.getApplicationNumber());

        // Step 3: Replace request application with existing application (contains all original data)
        birthRegistrationRequest.setBirthRegistrationApplications(Collections.singletonList(existingApplication));

        // Step 4: Update audit details
        enrichmentUtil.enrichBirthApplicationUponUpdate(birthRegistrationRequest);

        // Step 5: Transition workflow state
        workflowService.updateWorkflowStatus(birthRegistrationRequest);

        // Step 6: Push to Kafka for async persistence (now with complete application data)
        producer.push(UPDATE_BT_APPLICATION, birthRegistrationRequest);

        return birthRegistrationRequest.getBirthRegistrationApplications().get(0);
    }
}