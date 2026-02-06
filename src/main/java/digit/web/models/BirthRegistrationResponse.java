package digit.web.models;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import digit.web.models.BirthRegistrationApplication;
import org.egov.common.contract.response.ResponseInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;

import static digit.config.ServiceConstants.*;

/**
 * Contract class to send response. Array of  items are used in case of search results or response for create, whereas single  item is used for update
 */
@Schema(description = CONTRACT_CLASS_SEND_RESPONSE)
@Validated
@jakarta.annotation.Generated(value = EGOV_SPRINGBOOT_CODEGEN, date = "2025-03-17T09:03:34.962997600+05:30[Asia/Calcutta]")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthRegistrationResponse {
    @JsonProperty(RESPONSE_INFO)

    @Valid
    private ResponseInfo responseInfo = null;

    @JsonProperty(BIRTH_REGISTRATION_APPLICANT)
    @Valid
    private List<BirthRegistrationApplication> birthRegistrationApplications = null;

    /**
     *
     * @param birthRegistrationApplicationsItem
     * @return BirthRegistrationResponse
     */
    public BirthRegistrationResponse addBirthRegistrationApplicationsItem(BirthRegistrationApplication birthRegistrationApplicationsItem) {
        if (this.birthRegistrationApplications == null) {
            this.birthRegistrationApplications = new ArrayList<>();
        }
        this.birthRegistrationApplications.add(birthRegistrationApplicationsItem);
        return this;
    }

}
