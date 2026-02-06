package digit.web.models;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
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
 * BirthApplicationSearchCriteria
 */
@Validated
@jakarta.annotation.Generated(value = EGOV_SPRINGBOOT_CODEGEN, date = "2025-03-17T09:03:34.962997600+05:30[Asia/Calcutta]")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthApplicationSearchCriteria {

    @JsonProperty(TENANT)
    @NotNull
    private String tenantId = null;

    @JsonProperty(STATUS)
    private String status = null;

    @JsonProperty(IDS)
    @Size(max = 50)
    private List<String> ids = null;

    @JsonProperty(APPLICATIONNUMBER)
    @Size(min = 2, max = 64)
    private String applicationNumber = null;


    /**
     *
     * @param idsItem
     * @return BirthApplicationSearchCriteria
     */
    public BirthApplicationSearchCriteria addIdsItem(String idsItem) {
        if (this.ids == null) {
            this.ids = new ArrayList<>();
        }
        this.ids.add(idsItem);
        return this;
    }

}
