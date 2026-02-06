package digit.config;


import org.springframework.stereotype.Component;


@Component
public class ServiceConstants {

    public static final String EXTERNAL_SERVICE_EXCEPTION = "External Service threw an Exception: ";
    public static final String SEARCHER_SERVICE_EXCEPTION = "Exception while fetching from searcher: ";

    public static final String IDGEN_ERROR = "IDGEN ERROR";
    public static final String NO_IDS_FOUND_ERROR = "No ids returned from idgen Service";

    public static final String ERROR_WHILE_FETCHING_FROM_MDMS = "Exception occurred while fetching category lists from mdms: ";

    public static final String RES_MSG_ID = "uief87324";
    public static final String SUCCESSFUL = "successful";
    public static final String FAILED = "failed";

    public static final String URL = "url";
    public static final String URL_SHORTENING_ERROR_CODE = "URL_SHORTENING_ERROR";
    public static final String URL_SHORTENING_ERROR_MESSAGE = "Unable to shorten url: ";

    public static final String DOB_FORMAT_Y_M_D = "yyyy-MM-dd";
    public static final String DOB_FORMAT_D_M_Y = "dd/MM/yyyy";
    public static final String ILLEGAL_ARGUMENT_EXCEPTION_CODE = "IllegalArgumentException";
    public static final String OBJECTMAPPER_UNABLE_TO_CONVERT = "ObjectMapper not able to convertValue in userCall";
    public static final String DOB_FORMAT_D_M_Y_H_M_S = "dd-MM-yyyy HH:mm:ss";
    public static final String CREATED_DATE = "createdDate";
    public static final String LAST_MODIFIED_DATE = "lastModifiedDate";
    public static final String DOB = "dob";
    public static final String PWD_EXPIRY_DATE = "pwdExpiryDate";
    public static final String INVALID_DATE_FORMAT_CODE = "INVALID_DATE_FORMAT";
    public static final String INVALID_DATE_FORMAT_MESSAGE = "Failed to parse date format in user";
    public static final String CITIZEN_UPPER = "CITIZEN";
    public static final String CITIZEN_LOWER = "Citizen";
    public static final String USER = "user";
    public static final String EG_BT_APP_ERR= "EG_BT_APP_ERR";

    public static final String PARSING_ERROR = "PARSING ERROR";
    public static final String PARSING_ERROR_UNDERSCORE= "PARSING_ERROR";
    public static final String FAILED_TO_PARSE_BUSINESS_SERVICE_SEARCH = "Failed to parse response of workflow business service search";
    public static final String FAILED_PARSE_WORKFLOW_SEARCH = "Failed to parse workflow search response";
    public static final String BUSINESS_SERVICE_NOT_FOUND = "BUSINESSSERVICE_NOT_FOUND";
    public static final String THE_BUSINESS_SERVICE = "The businessService ";
    public static final String NOT_FOUND = " is not found";
    public static final String TENANTID = "?tenantId=";
    public static final String BUSINESS_SERVICES = "&businessServices=";
    public static final String PAYMENT_BIRTH_REG= "Payment for birth registration processed";
    public static final String PAY = "PAY";

    public static final String SAVE_BT_APPLICATION = "save-bt-application";
    public static final String UPDATE_BT_APPLICATION =  "update-bt-application";

    public static final String INVALID_ACCOUNTID = "INVALID_ACCOUNTID";
    public static final String NO_USEREXIST = "No user exist for the given accountId";

    public static final String USER_NOT_FOUND  = "USER_NOT_FOUND";
    public static final String NO_USER_UUIDS = "No user found for the uuids";

    public static final String BIRTH_SERVICE = "birth-services";
    public static final String BUSSINESS_SERVICE = "BTR";
    public static final String REG_CHARGE = "RegistrationCharges";
    public static final String QUOTE = "";
    public static final String TENANTID_MANDATORY_BT_CREATION= "tenantId is mandatory for creating birth registration applications";
    public static final String TENANT = "tenantId";
    public static final String APPLICATIONNUMBER = "applicationNumber";
    public static final String APPLICANT_ADDRESS = "applicantAddress";

    public static final String ID = "id";
    public static final String IDS = "ids";
    public static final String EGOV_SPRINGBOOT_CODEGEN = "org.egov.codegen.SpringBootCodegen";
    public static final String STATUS= "status";
    public static final String REQUEST_INFO = "RequestInfo";

    public static final String BIRTH_SEARCH_CRITERIA = "BirthApplicationSearchCriteria";
    public static final String OBJECT_HOLD_BIRTH_DETAILS = "A Object holds the basic data for a Birth Registration Application";
    public static final String BABY_FNAME = "babyFirstName";
    public static final String BABY_LNAME = "babyLastName";
    public static final String FATHER = "father";
    public static final String MOTHER = "mother";
    public static final String DOCTOR_NAME = "doctorName";
    public static final String HOSPITAL_NAME = "hospitalName";
    public static final String BIRTH_PLACE  = "placeOfBirth";
    public static final String BIRTH_TIME =  "timeOfBirth";
    public static final String ADDRESS = "address";
    public static final String WORKFLOW = "workflow";
    public static final String AUDIT_DETAILS = "auditDetails";
    public static final String BIRTH_REGISTRATION_APPLICANT = "BirthRegistrationApplications";

    public static final String CONTRACT_CLASS = "Contract class to receive request. Array of  items are used in case of create, whereas single  item is used for update";
    public static final String CONTRACT_CLASS_SEND_RESPONSE= "Contract class to send response. Array of  items are used in case of search results or response for create, whereas single  item is used for update";

    public static final String RESPONSE_INFO = "ResponseInfo";

    public static final String DIGIT = "digit";
    public static final String DIGIT_WEB_CONTROLLER = "digit.web.controllers" ;
    public static final String DIGTI_CONFIG = "digit.config" ;



}
