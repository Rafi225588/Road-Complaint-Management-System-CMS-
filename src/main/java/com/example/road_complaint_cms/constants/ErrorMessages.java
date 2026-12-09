package com.example.road_complaint_cms.constants;

public final class ErrorMessages {
    public static final String AUTHENTICATION_REQUIRED = "Authentication required";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String ACCESS_DENIED = "You do not have permission to perform this action";

    public static final String USER_NOT_FOUND = "User account not found";
    public static final String OFFICER_NOT_FOUND = "Officer not found";
    public static final String COMPLAINT_NOT_FOUND = "Complaint not found";
    public static final String ASSIGNMENT_NOT_FOUND = "Complaint assignment not found";
    public static final String RESOURCE_NOT_FOUND = "The requested resource was not found";

    public static final String OFFICER_ACCOUNT_REQUIRED = "Active and verified Officer account is required";
    public static final String OFFICER_NOT_ASSIGNED_TO_DISTRICT = "Officer is not assigned to this district";
    public static final String OFFICER_SLOT_TAKEN = "This officer type is already assigned to this district";

    public static final String INVALID_REQUEST = "Invalid request";
    public static final String MALFORMED_REQUEST_BODY = "Request body is missing or malformed";
    public static final String METHOD_NOT_ALLOWED = "HTTP method is not supported for this endpoint";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Content type is not supported";
    public static final String DATA_CONFLICT = "The request conflicts with existing data";

    public static final String EMAIL_SENDING_FAILED = "Unable to send email. Please try again later.";
    public static final String UNEXPECTED_ERROR = "Something went wrong";

    private ErrorMessages() {
    }
}
