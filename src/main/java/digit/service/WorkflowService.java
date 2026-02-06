package digit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import digit.config.BTRConfiguration;
import digit.repository.ServiceRequestRepository;
import digit.web.models.*;
import lombok.extern.slf4j.Slf4j;
import org.egov.common.contract.models.Workflow;
import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.models.RequestInfoWrapper;
import org.egov.common.contract.request.User;
import org.egov.common.contract.workflow.*;
import org.egov.tracer.model.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Service class for managing workflow operations.
 * Integrates with DIGIT Workflow Service for state transitions.
 * 
 * Workflow States for BTR (Birth Registration):
 * - INITIATED: Application created
 * - APPLIED: Application submitted for review
 * - APPROVED: Application approved by authority
 * - REJECTED: Application rejected
 * - PAID: Payment completed
 * 
 * @author DIGIT
 * @version 1.0
 */
@Component
@Slf4j
public class WorkflowService {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private ServiceRequestRepository repository;

    @Autowired
    private BTRConfiguration config;

    /**
     * Updates workflow status for all applications in the request.
     * Creates process instances and transitions them to the next state.
     * Syncs the resulting status back to the application object for persistence.
     * 
     * @param birthRegistrationRequest Request containing applications with workflow
     *                                 action
     */
    public void updateWorkflowStatus(BirthRegistrationRequest birthRegistrationRequest) {
        birthRegistrationRequest.getBirthRegistrationApplications().forEach(application -> {
            ProcessInstance processInstance = getProcessInstanceForBTR(application,
                    birthRegistrationRequest.getRequestInfo());
            ProcessInstanceRequest workflowRequest = new ProcessInstanceRequest(
                    birthRegistrationRequest.getRequestInfo(), Collections.singletonList(processInstance));
            State state = callWorkFlow(workflowRequest);

            // Sync the workflow status back to the application for persistence
            application.setStatus(state.getApplicationStatus());
            log.info("Workflow status updated for application {}: {}", application.getApplicationNumber(),
                    state.getApplicationStatus());
        });
    }

    /**
     * Calls the workflow service to transition the process instance.
     * 
     * @param workflowReq Request containing process instance details
     * @return The resulting state after transition
     * @throws CustomException if response parsing fails
     */
    public State callWorkFlow(ProcessInstanceRequest workflowReq) {

        ProcessInstanceResponse response = null;
        StringBuilder url = new StringBuilder(config.getWfHost().concat(config.getWfTransitionPath()));
        Object optional = repository.fetchResult(url, workflowReq);

        try {
            response = mapper.convertValue(optional, ProcessInstanceResponse.class);
        } catch (Exception e) {
            throw new CustomException("PARSING_ERROR", "Failed to parse workflow search response");
        }
        return response.getProcessInstances().get(0).getState();
    }

    /**
     * Creates a ProcessInstance object for workflow transition.
     * Maps application details to workflow process instance format.
     * 
     * @param application The birth registration application
     * @param requestInfo Request metadata
     * @return ProcessInstance configured for BTR workflow
     */
    private ProcessInstance getProcessInstanceForBTR(BirthRegistrationApplication application,
            RequestInfo requestInfo) {
        Workflow workflow = application.getWorkflow();

        ProcessInstance processInstance = new ProcessInstance();
        processInstance.setBusinessId(application.getApplicationNumber());
        processInstance.setAction(workflow.getAction());
        processInstance.setModuleName("birth-services");
        processInstance.setTenantId(application.getTenantId());
        processInstance.setBusinessService("BTR");
        processInstance.setDocuments(workflow.getDocuments());
        processInstance.setComment(workflow.getComments());

        if (!CollectionUtils.isEmpty(workflow.getAssignes())) {
            List<User> users = new ArrayList<>();

            workflow.getAssignes().forEach(uuid -> {
                User user = new User();
                user.setUuid(uuid);
                users.add(user);
            });

            processInstance.setAssignes(users);
        }

        return processInstance;

    }

    /**
     * Fetches the current workflow state for an application.
     * 
     * @param requestInfo Request metadata
     * @param tenantId    Tenant identifier
     * @param businessId  Application number (business ID in workflow)
     * @return Current ProcessInstance or null if not found
     */
    public ProcessInstance getCurrentWorkflow(RequestInfo requestInfo, String tenantId, String businessId) {

        RequestInfoWrapper requestInfoWrapper = RequestInfoWrapper.builder().requestInfo(requestInfo).build();

        StringBuilder url = getSearchURLWithParams(tenantId, businessId);

        Object res = repository.fetchResult(url, requestInfoWrapper);
        ProcessInstanceResponse response = null;

        try {
            response = mapper.convertValue(res, ProcessInstanceResponse.class);
        } catch (Exception e) {
            throw new CustomException("PARSING_ERROR", "Failed to parse workflow search response");
        }

        if (response != null && !CollectionUtils.isEmpty(response.getProcessInstances())
                && response.getProcessInstances().get(0) != null)
            return response.getProcessInstances().get(0);

        return null;
    }

    /**
     * Fetches the BTR business service configuration from workflow service.
     * 
     * @param application The birth registration application
     * @param requestInfo Request metadata
     * @return BusinessService configuration for BTR
     * @throws CustomException if business service not found
     */
    private BusinessService getBusinessService(BirthRegistrationApplication application, RequestInfo requestInfo) {
        String tenantId = application.getTenantId();
        StringBuilder url = getSearchURLWithParams(tenantId, "BTR");
        RequestInfoWrapper requestInfoWrapper = RequestInfoWrapper.builder().requestInfo(requestInfo).build();
        Object result = repository.fetchResult(url, requestInfoWrapper);
        BusinessServiceResponse response = null;
        try {
            response = mapper.convertValue(result, BusinessServiceResponse.class);
        } catch (IllegalArgumentException e) {
            throw new CustomException("PARSING ERROR", "Failed to parse response of workflow business service search");
        }

        if (CollectionUtils.isEmpty(response.getBusinessServices()))
            throw new CustomException("BUSINESSSERVICE_NOT_FOUND", "The businessService " + "BTR" + " is not found");

        return response.getBusinessServices().get(0);
    }

    /**
     * Builds the workflow service search URL with query parameters.
     * 
     * @param tenantId        Tenant identifier
     * @param businessService Business service code (BTR)
     * @return URL for workflow service search API
     */
    private StringBuilder getSearchURLWithParams(String tenantId, String businessService) {

        StringBuilder url = new StringBuilder(config.getWfHost());
        url.append(config.getWfBusinessServiceSearchPath());
        url.append("?tenantId=");
        url.append(tenantId);
        url.append("&businessServices=");
        url.append(businessService);
        return url;
    }

    /**
     * Creates a ProcessInstanceRequest for payment workflow action.
     * Used when processing payment for birth registration.
     * 
     * @param updateRequest Request containing application details
     * @return ProcessInstanceRequest configured for PAY action
     */
    public ProcessInstanceRequest getProcessInstanceForBirthRegistrationPayment(
            BirthRegistrationRequest updateRequest) {

        BirthRegistrationApplication application = updateRequest.getBirthRegistrationApplications().get(0);

        ProcessInstance process = ProcessInstance.builder()
                .businessService("BTR")
                .businessId(application.getApplicationNumber())
                .comment("Payment for birth registration processed")
                .moduleName("birth-services")
                .tenantId(application.getTenantId())
                .action("PAY")
                .build();

        return ProcessInstanceRequest.builder()
                .requestInfo(updateRequest.getRequestInfo())
                .processInstances(Arrays.asList(process))
                .build();

    }
}