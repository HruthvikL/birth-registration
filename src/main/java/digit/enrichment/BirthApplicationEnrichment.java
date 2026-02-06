package digit.enrichment;

import digit.service.UserService;
import digit.util.IdgenUtil;
import digit.util.UserUtil;
import digit.web.models.*;
import lombok.extern.slf4j.Slf4j;
import org.egov.common.contract.models.AuditDetails;
import org.egov.common.contract.request.User;
import org.egov.common.contract.user.UserDetailResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
/**
 * Enrichment service for Birth Registration applications.
 * Handles data enrichment during create, update, and search operations.
 * 
 * Responsibilities:
 * - Generate and set UUIDs for applications and addresses
 * - Fetch application numbers from IDGen service
 * - Set audit details (createdBy, createdTime, lastModifiedBy, lastModifiedTime)
 * - Enrich parent (father/mother) details from User Service during search
 * 
 * @author DIGIT
 * @version 1.0
 */
@Component
@Slf4j
public class BirthApplicationEnrichment {

    @Autowired
    private IdgenUtil idgenUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private UserUtil userUtils;


    /**
     * Enriches birth registration application during creation.
     * 
     * Enrichment includes:
     * - Application UUID (unique identifier)
     * - Application Number (from IDGen service, format: BTR-YYYY-NNNNNN)
     * - Audit details (createdBy, createdTime, lastModifiedBy, lastModifiedTime)
     * - Address UUID and linking to application
     * 
     * @param birthRegistrationRequest The request containing applications to enrich
     */
    public void enrichBirthApplication(BirthRegistrationRequest birthRegistrationRequest) {
        // Fetch application numbers from IDGen service
        List<String> birthRegistrationIdList = idgenUtil.getIdList(
                birthRegistrationRequest.getRequestInfo(), 
                birthRegistrationRequest.getBirthRegistrationApplications().get(0).getTenantId(), 
                "btr.registrationid", 
                "", 
                birthRegistrationRequest.getBirthRegistrationApplications().size());
        
        Integer index = 0;
        for (BirthRegistrationApplication application : birthRegistrationRequest.getBirthRegistrationApplications()) {
            // Set audit details with current user and timestamp
            AuditDetails auditDetails = AuditDetails.builder()
                    .createdBy(birthRegistrationRequest.getRequestInfo().getUserInfo().getUuid())
                    .createdTime(System.currentTimeMillis())
                    .lastModifiedBy(birthRegistrationRequest.getRequestInfo().getUserInfo().getUuid())
                    .lastModifiedTime(System.currentTimeMillis())
                    .build();
            application.setAuditDetails(auditDetails);

            // Generate unique application UUID
            application.setId(UUID.randomUUID().toString());

            // Set application number from IDGen
            application.setApplicationNumber(birthRegistrationIdList.get(index++));
            
            // Link address to application
            application.getAddress().setApplicationNumber(application.getId());

            // Generate unique address UUID
            application.getAddress().setId(UUID.randomUUID().toString());
        }
    }

    /**
     * Updates audit details during application update.
     * Sets lastModifiedBy and lastModifiedTime to current user and timestamp.
     * Initializes audit details if they don't exist.
     * 
     * @param birthRegistrationRequest The request containing application to update
     */
    public void enrichBirthApplicationUponUpdate(BirthRegistrationRequest birthRegistrationRequest) {
        BirthRegistrationApplication application = birthRegistrationRequest.getBirthRegistrationApplications().get(0);
        
        // Initialize audit details if null
        if(application.getAuditDetails() == null) {
            application.setAuditDetails(AuditDetails.builder().build());
        }
        
        application.getAuditDetails().setLastModifiedTime(System.currentTimeMillis());
        application.getAuditDetails().setLastModifiedBy(birthRegistrationRequest.getRequestInfo().getUserInfo().getUuid());
    }

    /**
     * Enriches father details from User Service during search.
     * Fetches complete user information using the stored UUID.
     * 
     * @param application The application to enrich with father details
     */
    public void enrichFatherApplicantOnSearch(BirthRegistrationApplication application) {
        UserDetailResponse fatherUserResponse = userService.searchUser(
                userUtils.getStateLevelTenant(application.getTenantId()),
                application.getFather().getUuid(),
                null);
        
        User fatherUser = fatherUserResponse.getUser().get(0);
        log.info("Enriching father details: {}", fatherUser.getName());
        
        User fatherApplicant = User.builder()
                .mobileNumber(fatherUser.getMobileNumber())
                .id(fatherUser.getId())
                .name(fatherUser.getName())
                .userName(fatherUser.getUserName())
                .type(fatherUser.getType())
                .roles(fatherUser.getRoles())
                .uuid(fatherUser.getUuid())
                .build();
        application.setFather(fatherApplicant);
    }

    /**
     * Enriches mother details from User Service during search.
     * Fetches complete user information using the stored UUID.
     * 
     * @param application The application to enrich with mother details
     */
    public void enrichMotherApplicantOnSearch(BirthRegistrationApplication application) {
        UserDetailResponse motherUserResponse = userService.searchUser(
                userUtils.getStateLevelTenant(application.getTenantId()),
                application.getMother().getUuid(),
                null);
        
        User motherUser = motherUserResponse.getUser().get(0);
        log.info("Enriching mother details: {}", motherUser.getName());
        
        User motherApplicant = User.builder()
                .mobileNumber(motherUser.getMobileNumber())
                .id(motherUser.getId())
                .name(motherUser.getName())
                .userName(motherUser.getUserName())
                .type(motherUser.getType())
                .roles(motherUser.getRoles())
                .uuid(motherUser.getUuid())
                .build();
        application.setMother(motherApplicant);
    }
}