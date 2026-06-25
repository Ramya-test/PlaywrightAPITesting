package org.banking;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import org.banking.base.BaseAPITest;
import org.banking.constants.TestConstants;
import org.banking.utilities.APIRequestUtility;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * Refactored User API Testing class implementing best practices.
 * 
 * Key Improvements:
 * 1. Extends BaseAPITest for common setup/teardown logic
 * 2. Uses TestConstants to eliminate hardcoded values
 * 3. Uses APIRequestUtility to reduce code duplication
 * 4. Better code organization and readability
 * 5. Proper resource management with teardown
 * 6. Consistent logging and error handling
 * 
 * Test Execution Flow:
 * adminLogin → UserCreation → userUpdate → updateUserStatus → 
 * getUserDetailsById → accountCreation → depositForNewAcct → 
 * updatenewAccount → getAccountByAcctID
 */
public class UserAPITesting extends BaseAPITest {

    private Integer userID;
    private String acctID;

    /**
     * Test 1: Admin Login
     * Authenticates as admin user and retrieves access token.
     */
    @Test(dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void adminLogin(java.util.Map<String, String> data) {
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("emailId", data.getOrDefault("emailId", TestConstants.ADMIN_EMAIL));
        loginBody.put("password", data.getOrDefault("password", TestConstants.ADMIN_PASSWORD));

        APIResponse response = apiReqContObj.post(TestConstants.LOGIN_ENDPOINT,
                APIRequestUtility.createLoginRequestOptions(loginBody));

        token = APIRequestUtility.getStringFieldFromResponse(response, TestConstants.ACCESS_TOKEN_FIELD);
        APIRequestUtility.logFieldValue("Access Token", token);
        APIRequestUtility.logResponseDetails(response, "adminLogin");
    }

    /**
     * Test 2: User Creation
     * Creates a new user account and stores the user ID.
     * Depends on: adminLogin
     */
    @Test(dependsOnMethods = "adminLogin", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void UserCreation(java.util.Map<String, String> data) {
        Map<String, String> registrationBody = new HashMap<>();
        registrationBody.put("firstName", data.getOrDefault("firstName", TestConstants.USER_FIRST_NAME));
        registrationBody.put("lastName", data.getOrDefault("lastName", TestConstants.USER_LAST_NAME));
        registrationBody.put("emailId", data.getOrDefault("emailId", TestConstants.USER_EMAIL));
        registrationBody.put("contactNumber", data.getOrDefault("contactNumber", TestConstants.USER_CONTACT));
        registrationBody.put("password", data.getOrDefault("password", TestConstants.USER_PASSWORD));

        APIResponse response = apiReqContObj.post(TestConstants.USER_REGISTER_ENDPOINT,
                APIRequestUtility.createRequestOptions(token, registrationBody));

        userID = APIRequestUtility.getIntegerFieldFromResponse(response, TestConstants.USER_ID_FIELD);
        APIRequestUtility.logFieldValue("User ID", userID);
        APIRequestUtility.logResponseDetails(response, "UserCreation");
    }

    /**
     * Test 3: User Profile Update
     * Updates user's profile with additional details like address, occupation, etc.
     * Depends on: UserCreation
     */
    @Test(dependsOnMethods = "UserCreation", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void userUpdate(java.util.Map<String, String> data) {
        Map<String, String> updateBody = new HashMap<>();
        updateBody.put("firstName", data.getOrDefault("firstName", TestConstants.USER_FIRST_NAME));
        updateBody.put("lastName", data.getOrDefault("lastName", TestConstants.USER_LAST_NAME));
        updateBody.put("contactNo", data.getOrDefault("contactNo", TestConstants.USER_CONTACT));
        updateBody.put("address", data.getOrDefault("address", TestConstants.USER_ADDRESS));
        updateBody.put("gender", data.getOrDefault("gender", TestConstants.USER_GENDER));
        updateBody.put("occupation", data.getOrDefault("occupation", TestConstants.USER_OCCUPATION));
        updateBody.put("martialStatus", data.getOrDefault("martialStatus", TestConstants.USER_MARITAL_STATUS));
        updateBody.put("nationality", data.getOrDefault("nationality", TestConstants.USER_NATIONALITY));

        APIResponse response = apiReqContObj.put(TestConstants.USER_UPDATE_ENDPOINT + userID,
                APIRequestUtility.createRequestOptions(token, updateBody));

        JsonObject responseJson = APIRequestUtility.parseResponse(response);
        String responseMessage = responseJson.get(TestConstants.RESPONSE_MESSAGE_FIELD).getAsString();
        
        Assert.assertEquals(responseMessage, TestConstants.USER_UPDATE_SUCCESS_MSG,
                "User update should return success message");
        APIRequestUtility.logResponseDetails(response, "userUpdate");
    }

    /**
     * Test 4: Update User Status to APPROVED
     * Changes the user's status from default to APPROVED.
     * Depends on: userUpdate
     */
    @Test(dependsOnMethods = "userUpdate", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void updateUserStatus(java.util.Map<String, String> data) {
        Map<String, String> statusBody = new HashMap<>();
        statusBody.put("status", data.getOrDefault("status", TestConstants.ACCOUNT_STATUS_APPROVED));

        APIResponse response = apiReqContObj.patch(TestConstants.USER_UPDATE_ENDPOINT + userID,
                APIRequestUtility.createRequestOptions(token, statusBody));

        JsonObject responseJson = APIRequestUtility.parseResponse(response);
        String responseMessage = responseJson.get(TestConstants.RESPONSE_MESSAGE_FIELD).getAsString();
        
        Assert.assertEquals(responseMessage, TestConstants.USER_STATUS_UPDATE_SUCCESS_MSG,
                "User status update should return success message");
        APIRequestUtility.logResponseDetails(response, "updateUserStatus");
    }

    /**
     * Test 5: Get User Details by ID
     * Retrieves user details and validates that user exists with APPROVED status.
     * Depends on: updateUserStatus
     */
    @Test(dependsOnMethods = "updateUserStatus", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void getUserDetailsById(java.util.Map<String, String> data) {
        APIResponse response = apiReqContObj.get(TestConstants.USER_UPDATE_ENDPOINT + userID,
                APIRequestUtility.createGetRequestOptions(token));

        JsonObject responseJson = APIRequestUtility.parseResponse(response);
        Integer retrievedUserId = APIRequestUtility.getIntegerFieldFromResponse(response, TestConstants.USER_ID_FIELD);
        String userStatus = responseJson.get(TestConstants.STATUS_FIELD).getAsString();
        
        Assert.assertEquals(retrievedUserId, userID, "Retrieved user ID should match created user ID");
        Assert.assertEquals(userStatus, TestConstants.ACCOUNT_STATUS_APPROVED,
                "User status should be APPROVED");
        APIRequestUtility.logResponseDetails(response, "getUserDetailsById");
    }

    /**
     * Test 6: Account Creation
     * Creates a savings account for the approved user.
     * Depends on: getUserDetailsById
     */
    @Test(dependsOnMethods = "getUserDetailsById", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void accountCreation(java.util.Map<String, String> data) {
        Map<String, String> accountBody = new HashMap<>();
        accountBody.put("accountType", data.getOrDefault("accountType", TestConstants.ACCOUNT_TYPE));
        accountBody.put("userId", data.getOrDefault("userId", userID == null ? "" : userID.toString()));

        APIResponse response = apiReqContObj.post(TestConstants.ACCOUNTS_ENDPOINT,
                APIRequestUtility.createRequestOptions(token, accountBody));

        acctID = APIRequestUtility.getStringFieldFromResponse(response, TestConstants.MESSAGE_FIELD);
        APIRequestUtility.logFieldValue("Account ID", acctID);
        
        Assert.assertEquals(response.status(), TestConstants.CREATED_STATUS_CODE,
                "Account creation should return status 201");
        APIRequestUtility.logResponseDetails(response, "accountCreation");
    }

    /**
     * Test 7: Initial Deposit to New Account
     * Deposits initial amount to activate the newly created account.
     * Depends on: accountCreation
     */
    @Test(dependsOnMethods = "accountCreation", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void depositForNewAcct(java.util.Map<String, String> data) {
        Map<String, String> transactionBody = new HashMap<>();
        transactionBody.put("accountId", data.getOrDefault("accountId", acctID));
        transactionBody.put("transactionType", data.getOrDefault("transactionType", TestConstants.TRANSACTION_TYPE_DEPOSIT));
        transactionBody.put("amount", data.getOrDefault("amount", TestConstants.DEPOSIT_AMOUNT));
        transactionBody.put("description", data.getOrDefault("description", TestConstants.DEPOSIT_DESCRIPTION));

        APIResponse response = apiReqContObj.post(TestConstants.TRANSACTIONS_ENDPOINT,
                APIRequestUtility.createRequestOptions(token, transactionBody));

        JsonObject responseJson = APIRequestUtility.parseResponse(response);
        String transactionStatus = responseJson.get(TestConstants.STATUS_FIELD).getAsString();
        
        Assert.assertEquals(transactionStatus, TestConstants.TRANSACTION_STATUS_COMPLETED,
                "Transaction should be completed");
        APIRequestUtility.logResponseDetails(response, "depositForNewAcct");
    }

    /**
     * Test 8: Activate Account
     * Changes account status from INACTIVE to ACTIVE after deposit confirmation.
     * Depends on: depositForNewAcct
     */
    @Test(dependsOnMethods = "depositForNewAcct", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void updatenewAccount(java.util.Map<String, String> data) {
        Map<String, String> accountStatusBody = new HashMap<>();
        accountStatusBody.put("accountStatus", data.getOrDefault("accountStatus", TestConstants.ACCOUNT_STATUS_ACTIVE));

        APIResponse response = apiReqContObj.patch(TestConstants.ACCOUNTS_ENDPOINT + "?accountNumber=" + acctID,
                APIRequestUtility.createRequestOptions(token, accountStatusBody));

        String responseMessage = APIRequestUtility.getStringFieldFromResponse(response, TestConstants.MESSAGE_FIELD);
        
        Assert.assertEquals(responseMessage, TestConstants.ACCOUNT_UPDATE_SUCCESS_MSG,
                "Account update should return success message");
        APIRequestUtility.logResponseDetails(response, "updatenewAccount");
    }

    /**
     * Test 9: Get Account Details by Account ID
     * Final verification that the account is ACTIVE and ready for use.
     * Depends on: updatenewAccount
     */
    @Test(dependsOnMethods = "updatenewAccount", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void getAccountByAcctID(java.util.Map<String, String> data) {
        APIResponse response = apiReqContObj.get(TestConstants.ACCOUNTS_ENDPOINT + "?accountNumber=" + acctID,
                APIRequestUtility.createGetRequestOptions(token));

        String accountStatus = APIRequestUtility.getStringFieldFromResponse(response, TestConstants.ACCOUNT_STATUS_FIELD);
        
        Assert.assertEquals(accountStatus, TestConstants.ACCOUNT_STATUS_ACTIVE,
                "Account status should be ACTIVE");
        APIRequestUtility.logResponseDetails(response, "getAccountByAcctID");
    }

    // ==================== Helper Methods for Creating Request Bodies ====================

    /**
     * Creates login request body with admin credentials.
     */
    private Map<String, String> createLoginBody() {
        Map<String, String> body = new HashMap<>();
        body.put("emailId", TestConstants.ADMIN_EMAIL);
        body.put("password", TestConstants.ADMIN_PASSWORD);
        return body;
    }

    /**
     * Creates user registration request body.
     */
    private Map<String, String> createRegistrationBody() {
        Map<String, String> body = new HashMap<>();
        body.put("firstName", TestConstants.USER_FIRST_NAME);
        body.put("lastName", TestConstants.USER_LAST_NAME);
        body.put("emailId", TestConstants.USER_EMAIL);
        body.put("contactNumber", TestConstants.USER_CONTACT);
        body.put("password", TestConstants.USER_PASSWORD);
        return body;
    }

    /**
     * Creates user profile update request body.
     */
    private Map<String, String> createUserUpdateBody() {
        Map<String, String> body = new HashMap<>();
        body.put("firstName", TestConstants.USER_FIRST_NAME);
        body.put("lastName", TestConstants.USER_LAST_NAME);
        body.put("contactNo", TestConstants.USER_CONTACT);
        body.put("address", TestConstants.USER_ADDRESS);
        body.put("gender", TestConstants.USER_GENDER);
        body.put("occupation", TestConstants.USER_OCCUPATION);
        body.put("martialStatus", TestConstants.USER_MARITAL_STATUS);
        body.put("nationality", TestConstants.USER_NATIONALITY);
        return body;
    }

    /**
     * Creates user status update request body.
     */
    private Map<String, String> createStatusUpdateBody() {
        Map<String, String> body = new HashMap<>();
        body.put("status", TestConstants.ACCOUNT_STATUS_APPROVED);
        return body;
    }

    /**
     * Creates account creation request body.
     */
    private Map<String, String> createAccountCreationBody() {
        Map<String, String> body = new HashMap<>();
        body.put("accountType", TestConstants.ACCOUNT_TYPE);
        body.put("userId", userID.toString());
        return body;
    }

    /**
     * Creates deposit transaction request body.
     */
    private Map<String, String> createDepositTransactionBody() {
        Map<String, String> body = new HashMap<>();
        body.put("accountId", acctID);
        body.put("transactionType", TestConstants.TRANSACTION_TYPE_DEPOSIT);
        body.put("amount", TestConstants.DEPOSIT_AMOUNT);
        body.put("description", TestConstants.DEPOSIT_DESCRIPTION);
        return body;
    }

    /**
     * Creates account status update request body.
     */
    private Map<String, String> createAccountStatusUpdateBody() {
        Map<String, String> body = new HashMap<>();
        body.put("accountStatus", TestConstants.ACCOUNT_STATUS_ACTIVE);
        return body;
    }
}



