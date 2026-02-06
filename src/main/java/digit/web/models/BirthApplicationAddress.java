package digit.web.models;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

import org.egov.common.contract.models.Address;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;

import static digit.config.ServiceConstants.*;

/**
 * BirthApplicationAddress
 */
@Validated
@jakarta.annotation.Generated(value = EGOV_SPRINGBOOT_CODEGEN, date = "2024-05-03T11:52:56.302336279+05:30[Asia/Kolkata]")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthApplicationAddress {
    @JsonProperty(ID)
    @Valid
    private String id = null;

    @JsonProperty(TENANT)
    @NotNull
    @Size(min = 2, max = 64)
    private String tenantId = null;

    @JsonProperty(APPLICATIONNUMBER)
    private String applicationNumber = null;

    @JsonProperty(APPLICANT_ADDRESS)
    @Valid
    private Address applicantAddress = null;


}
