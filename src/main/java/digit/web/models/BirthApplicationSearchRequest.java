package digit.web.models;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.egov.common.contract.request.RequestInfo;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;

import static digit.config.ServiceConstants.BIRTH_SEARCH_CRITERIA;
import static digit.config.ServiceConstants.REQUEST_INFO;

/**
 * BirthApplicationSearchCriteria
 */
@Validated
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthApplicationSearchRequest {

    @JsonProperty(REQUEST_INFO)
    @Valid
    private RequestInfo requestInfo = null;

    @JsonProperty(BIRTH_SEARCH_CRITERIA)
    @Valid
    private BirthApplicationSearchCriteria birthApplicationSearchCriteria = null;

}
