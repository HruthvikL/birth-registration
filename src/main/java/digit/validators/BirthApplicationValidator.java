package digit.validators;

import digit.repository.BirthRegistrationRepository;
import digit.web.models.BirthApplicationSearchCriteria;
import digit.web.models.BirthRegistrationApplication;
import digit.web.models.BirthRegistrationRequest;
import org.egov.tracer.model.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import static digit.config.ServiceConstants.EG_BT_APP_ERR;
import static digit.config.ServiceConstants.TENANTID_MANDATORY_BT_CREATION;

/**
 * Validator for Birth Registration applications.
 * Performs validation checks before create and update operations.
 * 
 * @author DIGIT
 * @version 1.0
 */
@Component
public class BirthApplicationValidator {

    @Autowired
    private BirthRegistrationRepository repository;

    /**
     * Validates birth registration application during creation.
     * Checks for mandatory fields like tenantId.
     * 
     * @param birthRegistrationRequest The request to validate
     * @throws CustomException if validation fails
     */
    public void validateBirthApplication(BirthRegistrationRequest birthRegistrationRequest) {
        birthRegistrationRequest.getBirthRegistrationApplications().forEach(application -> {
            if(ObjectUtils.isEmpty(application.getTenantId()))
                throw new CustomException(EG_BT_APP_ERR, TENANTID_MANDATORY_BT_CREATION);
        });
    }

    /**
     * Validates birth registration application during update operations.
     * Only validates essential fields required for workflow updates.
     * 
     * @param birthRegistrationRequest The update request to validate
     * @throws CustomException if validation fails
     */
    public void validateUpdateApplication(BirthRegistrationRequest birthRegistrationRequest) {
        birthRegistrationRequest.getBirthRegistrationApplications().forEach(application -> {
            // Validate tenantId is present
            if(ObjectUtils.isEmpty(application.getTenantId()))
                throw new CustomException(EG_BT_APP_ERR, TENANTID_MANDATORY_BT_CREATION);
            
            // Validate applicationNumber is present for update
            if(ObjectUtils.isEmpty(application.getApplicationNumber()))
                throw new CustomException(EG_BT_APP_ERR, "Application number is mandatory for update operations");
            
            // Validate workflow is present
            if(ObjectUtils.isEmpty(application.getWorkflow()))
                throw new CustomException(EG_BT_APP_ERR, "Workflow action is mandatory for update operations");
            
            if(ObjectUtils.isEmpty(application.getWorkflow().getAction()))
                throw new CustomException(EG_BT_APP_ERR, "Workflow action cannot be null");
        });
    }

    /**
     * Validates that an application exists in the database.
     * Used during update operations to ensure the application being updated exists.
     * 
     * @param birthRegistrationApplication Application with applicationNumber to validate
     * @return The existing application from database
     * @throws IndexOutOfBoundsException if application not found
     */
    public BirthRegistrationApplication validateApplicationExistence(BirthRegistrationApplication birthRegistrationApplication) {
        return repository.getApplications(
                BirthApplicationSearchCriteria.builder()
                        .applicationNumber(birthRegistrationApplication.getApplicationNumber())
                        .build()
        ).get(0);
    }
}