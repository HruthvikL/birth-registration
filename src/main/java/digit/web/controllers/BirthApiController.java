package digit.web.controllers;

import digit.service.BirthRegistrationService;
import digit.util.ResponseInfoFactory;
import digit.web.models.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import org.egov.common.contract.response.ResponseInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestMapping;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller for Birth Registration APIs.
 * Exposes endpoints for creating, searching, and updating birth registration
 * applications.
 * 
 * Base URL: /birth-registration
 * 
 * Endpoints:
 * - POST /registration/v1/_create - Create new birth registration
 * - POST /v1/registration/_search - Search birth registrations
 * - POST /registration/v1/_update - Update birth registration (workflow
 * transitions)
 * 
 * @author DIGIT
 * @version 1.0
 */
@jakarta.annotation.Generated(value = "org.egov.codegen.SpringBootCodegen", date = "2024-03-07T11:10:12.732364039+05:30[Asia/Kolkata]")
@Controller
@RequestMapping("")
public class BirthApiController {

        private final ObjectMapper objectMapper;

        private final HttpServletRequest request;

        private BirthRegistrationService birthRegistrationService;

        @Autowired
        private ResponseInfoFactory responseInfoFactory;

        @Autowired
        public BirthApiController(ObjectMapper objectMapper, HttpServletRequest request,
                        BirthRegistrationService birthRegistrationService) {
                this.objectMapper = objectMapper;
                this.request = request;
                this.birthRegistrationService = birthRegistrationService;
        }

        /**
         * Creates a new birth registration application.
         * 
         * @param birthRegistrationRequest Request containing birth details, parent
         *                                 info, and workflow action
         * @return Response with created application(s) and generated application number
         */
        @RequestMapping(value = "/registration/v1/_create", method = RequestMethod.POST)
        public ResponseEntity<BirthRegistrationResponse> v1RegistrationCreatePost(
                        @ApiParam(value = "Birth Registration Application details with RequestInfo", required = true) @Valid @RequestBody BirthRegistrationRequest birthRegistrationRequest) {

                List<BirthRegistrationApplication> applications = birthRegistrationService
                                .registerBtRequest(birthRegistrationRequest);
                ResponseInfo responseInfo = responseInfoFactory
                                .createResponseInfoFromRequestInfo(birthRegistrationRequest.getRequestInfo(), true);
                BirthRegistrationResponse response = BirthRegistrationResponse.builder()
                                .birthRegistrationApplications(applications)
                                .responseInfo(responseInfo)
                                .build();
                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        /**
         * Searches for birth registration applications based on criteria.
         * 
         * @param birthApplicationSearchRequest Request containing search criteria
         *                                      (tenantId, applicationNumber, status)
         * @return Response with matching application(s)
         */
        @RequestMapping(value = "/v1/registration/_search", method = RequestMethod.POST)
        public ResponseEntity<BirthRegistrationResponse> v1RegistrationSearchPost(
                        @ApiParam(value = "Search criteria with RequestInfo", required = true) @Valid @RequestBody BirthApplicationSearchRequest birthApplicationSearchRequest) {

                List<BirthRegistrationApplication> applications = birthRegistrationService.searchBtApplications(
                                birthApplicationSearchRequest.getRequestInfo(),
                                birthApplicationSearchRequest.getBirthApplicationSearchCriteria());
                ResponseInfo responseInfo = responseInfoFactory.createResponseInfoFromRequestInfo(
                                birthApplicationSearchRequest.getRequestInfo(), true);
                BirthRegistrationResponse response = BirthRegistrationResponse.builder()
                                .birthRegistrationApplications(applications)
                                .responseInfo(responseInfo)
                                .build();
                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        /**
         * Updates an existing birth registration application.
         * Used for workflow state transitions (APPROVE, REJECT, PAY, etc.).
         * Only requires applicationNumber and workflow action for update operations.
         * 
         * @param birthRegistrationRequest Request containing application number and
         *                                 workflow action
         * @return Response with updated application
         */
        @RequestMapping(value = "/registration/v1/_update", method = RequestMethod.POST)
        public ResponseEntity<BirthRegistrationResponse> v1RegistrationUpdatePost(
                        @ApiParam(value = "Update request with workflow action", required = true) @RequestBody BirthRegistrationRequest birthRegistrationRequest) {

                BirthRegistrationApplication application = birthRegistrationService
                                .updateBtApplication(birthRegistrationRequest);
                ResponseInfo responseInfo = responseInfoFactory
                                .createResponseInfoFromRequestInfo(birthRegistrationRequest.getRequestInfo(), true);
                BirthRegistrationResponse response = BirthRegistrationResponse.builder()
                                .birthRegistrationApplications(Collections.singletonList(application))
                                .responseInfo(responseInfo)
                                .build();
                return new ResponseEntity<>(response, HttpStatus.OK);
        }
}
