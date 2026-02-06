package digit.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.egov.common.contract.models.AuditDetails;
import org.egov.common.contract.models.Workflow;
import org.egov.common.contract.request.User;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;

import static digit.config.ServiceConstants.*;

/**
 * A Object holds the basic data for a Birth Registration Application
 */
@Schema(description = OBJECT_HOLD_BIRTH_DETAILS)
@Validated
@jakarta.annotation.Generated(value = EGOV_SPRINGBOOT_CODEGEN, date = "2025-03-17T09:03:34.962997600+05:30[Asia/Calcutta]")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthRegistrationApplication {
    @JsonProperty(ID)
    @Size(min = 2, max = 64)
    private String id = null;

    @JsonProperty(TENANT)
    @NotNull
    @Size(min = 2, max = 64)
    private String tenantId = null;

    @JsonProperty(APPLICATIONNUMBER)
    @Size(min = 2, max = 64)
    private String applicationNumber = null;

    @JsonProperty(STATUS)
    @Size(min = 2, max = 64)
    private String status = null;

    @JsonProperty(BABY_FNAME)
    @NotNull
    @Size(min = 2, max = 64)
    private String babyFirstName = null;

    @JsonProperty(BABY_LNAME)
    @Size(min = 2, max = 64)
    private String babyLastName = null;

    @JsonProperty(FATHER)
    @NotNull
    @Valid
    private User father = null;

    @JsonProperty(MOTHER)
    @NotNull
    @Valid
    private User mother = null;

    @JsonProperty(DOCTOR_NAME)
    @NotNull
    @Size(min = 2, max = 128)
    private String doctorName = null;

    @JsonProperty(HOSPITAL_NAME)
    @NotNull
    @Size(min = 2, max = 64)
    private String hospitalName = null;

    @JsonProperty(BIRTH_PLACE)
    @NotNull
    @Size(min = 2, max = 64)
    private String placeOfBirth = null;

    @JsonProperty(BIRTH_TIME)
    private Integer timeOfBirth = null;

    @JsonProperty(ADDRESS)
    @Valid
    private BirthApplicationAddress address = null;

    @JsonProperty(WORKFLOW)
    @Valid
    private Workflow workflow = null;

    @JsonProperty(AUDIT_DETAILS)
    @Valid
    private AuditDetails auditDetails = null;

}
