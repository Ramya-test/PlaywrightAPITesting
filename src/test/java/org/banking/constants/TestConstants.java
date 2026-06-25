package org.banking.constants;

/**
 * Constants class to centralize all hardcoded values used in API testing.
 * Following DRY (Don't Repeat Yourself) principle for maintainability.
 */
public class TestConstants {

    // API Base Configuration
    public static final String BASE_URL = "https://prepared-accurately-worm.ngrok-free.app";

    // Admin Credentials
    public static final String ADMIN_EMAIL = "super_user";
    public static final String ADMIN_PASSWORD = "Ganesha@1992";

    // User Registration Data
    public static final String USER_FIRST_NAME = "Test";
    public static final String USER_LAST_NAME = "Rash6";
    public static final String USER_EMAIL = "TestRash7@gmail.com";
    public static final String USER_CONTACT = "8981958867";
    public static final String USER_PASSWORD = "Adam@1234";

    // User Profile Update Data
    public static final String USER_ADDRESS = "RTM layout";
    public static final String USER_GENDER = "male";
    public static final String USER_OCCUPATION = "Engineer";
    public static final String USER_MARITAL_STATUS = "Single";
    public static final String USER_NATIONALITY = "Indian";

    // Account Configuration
    public static final String ACCOUNT_TYPE = "SAVINGS_ACCOUNT";
    public static final String ACCOUNT_STATUS_ACTIVE = "ACTIVE";
    public static final String ACCOUNT_STATUS_APPROVED = "APPROVED";

    // Transaction Configuration
    public static final String TRANSACTION_TYPE_DEPOSIT = "DEPOSIT";
    public static final String DEPOSIT_AMOUNT = "5000";
    public static final String DEPOSIT_DESCRIPTION = "5000 has successfully credited to account";
    public static final String TRANSACTION_STATUS_COMPLETED = "COMPLETED";

    // API Endpoints
    public static final String LOGIN_ENDPOINT = "/api/users/login";
    public static final String USER_REGISTER_ENDPOINT = "/api/users/register";
    public static final String USER_UPDATE_ENDPOINT = "/api/users/";
    public static final String ACCOUNTS_ENDPOINT = "/accounts";
    public static final String TRANSACTIONS_ENDPOINT = "/transactions";

    // Expected Response Messages
    public static final String USER_UPDATE_SUCCESS_MSG = "user updated successfully";
    public static final String USER_STATUS_UPDATE_SUCCESS_MSG = "User updated successfully";
    public static final String ACCOUNT_UPDATE_SUCCESS_MSG = "Account updated successfully";

    // Response Status Codes
    public static final int CREATED_STATUS_CODE = 201;

    // JSON Field Names
    public static final String ACCESS_TOKEN_FIELD = "access_token";
    public static final String USER_ID_FIELD = "userId";
    public static final String MESSAGE_FIELD = "message";
    public static final String RESPONSE_MESSAGE_FIELD = "responseMessage";
    public static final String STATUS_FIELD = "status";
    public static final String ACCOUNT_STATUS_FIELD = "accountStatus";

    // HTTP Headers
    public static final String CONTENT_TYPE_HEADER = "Content-Type";
    public static final String APPLICATION_JSON = "application/json";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    private TestConstants() {
        // Private constructor to prevent instantiation
        throw new AssertionError("Cannot instantiate constants class");
    }
}

