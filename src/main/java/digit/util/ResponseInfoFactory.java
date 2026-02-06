package digit.util;

import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.response.ResponseInfo;
import org.springframework.stereotype.Component;

import static digit.config.ServiceConstants.*;

@Component
public class ResponseInfoFactory {

    /**
     *
     * @param requestInfo
     * @param success
     * @return ResponseInfo
     */
    public ResponseInfo createResponseInfoFromRequestInfo(final RequestInfo requestInfo, final Boolean success) {

        final String apiId = requestInfo != null ? requestInfo.getApiId() : QUOTE;
        final String ver = requestInfo != null ? requestInfo.getVer() : QUOTE;
        Long ts = null;
        if(requestInfo!=null)
            ts = requestInfo.getTs();
        final String resMsgId = "res_" + System.currentTimeMillis();
        final String msgId = requestInfo != null ? requestInfo.getMsgId() : QUOTE;
        final String responseStatus = success ? SUCCESSFUL : FAILED;

        return ResponseInfo.builder().apiId(apiId).ver(ver).ts(ts).resMsgId(resMsgId).msgId(msgId).resMsgId(resMsgId)
                .status(responseStatus).build();
    }

}