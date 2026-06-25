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
 * Tests for the /fund-transfers endpoint.
 *
 * This class covers a positive happy-path transfer and several negative validation scenarios:
 * - Negative amount
 * - Insufficient balance
 * - Invalid account numbers
 *
 * NOTE: Expected response codes/messages are based on common API behaviour. If the real API
 * returns different status codes or message keys, adjust the assertions accordingly.
 */
public class FundTransferTest extends BaseAPITest {

    private static final String FUND_TRANSFER_ENDPOINT = "/fund-transfers";
    // Sample test accounts and amounts (adjust to your test environment)
    private static final String FROM_ACCOUNT = "0600140000007";
    private static final String TO_ACCOUNT = "0600140000008";
    private static final String VALID_AMOUNT = "1000";
    private static final String NEGATIVE_AMOUNT = "-500";
    private static final String HUGE_AMOUNT = "9999999999";

    /**
     * Logs in as admin and stores the bearer token for subsequent requests.
     */
    @Test(dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void loginAsAdmin(java.util.Map<String, String> data) {
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("emailId", data.getOrDefault("emailId", TestConstants.ADMIN_EMAIL));
        loginBody.put("password", data.getOrDefault("password", TestConstants.ADMIN_PASSWORD));

        APIResponse response = apiReqContObj.post(TestConstants.LOGIN_ENDPOINT,
                APIRequestUtility.createLoginRequestOptions(loginBody));

        token = APIRequestUtility.getStringFieldFromResponse(response, TestConstants.ACCESS_TOKEN_FIELD);
        APIRequestUtility.logFieldValue("Access Token", token);
        APIRequestUtility.logResponseDetails(response, "loginAsAdmin");
    }

    /**
     * Happy-path: transfer funds between two valid accounts.
     */
    @Test(dependsOnMethods = "loginAsAdmin", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void shouldTransferFundsSuccessfully(java.util.Map<String, String> data) {
        String from = data.getOrDefault("fromAccount", FROM_ACCOUNT);
        String to = data.getOrDefault("toAccount", TO_ACCOUNT);
        String amount = data.getOrDefault("amount", VALID_AMOUNT);

        APIResponse response = sendFundTransfer(from, to, amount);

        APIRequestUtility.logResponseDetails(response, "shouldTransferFundsSuccessfully");

        Assert.assertTrue(response.ok(), "Fund transfer request must succeed");

        JsonObject json = APIRequestUtility.parseResponse(response);
        if (json.has(TestConstants.STATUS_FIELD)) {
            Assert.assertEquals(json.get(TestConstants.STATUS_FIELD).getAsString(),
                    TestConstants.TRANSACTION_STATUS_COMPLETED, "Transaction status must be COMPLETED");
        }
    }

    /**
     * Validation: negative amounts must be rejected by the API.
     */
    @Test(dependsOnMethods = "loginAsAdmin", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void shouldRejectNegativeAmount(java.util.Map<String, String> data) {
        String from = data.getOrDefault("fromAccount", FROM_ACCOUNT);
        String to = data.getOrDefault("toAccount", TO_ACCOUNT);
        String amount = data.getOrDefault("amount", NEGATIVE_AMOUNT);

        APIResponse response = sendFundTransfer(from, to, amount);

        APIRequestUtility.logResponseDetails(response, "shouldRejectNegativeAmount");

        assertClientErrorWithKeywords(response, "invalid", "negative", "amount");
    }

    /**
     * Validation: attempts to transfer more than the available balance should be rejected.
     */
    @Test(dependsOnMethods = "loginAsAdmin", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void shouldRejectIfInsufficientBalance(java.util.Map<String, String> data) {
        String from = data.getOrDefault("fromAccount", FROM_ACCOUNT);
        String to = data.getOrDefault("toAccount", TO_ACCOUNT);
        String amount = data.getOrDefault("amount", HUGE_AMOUNT);

        APIResponse response = sendFundTransfer(from, to, amount);

        APIRequestUtility.logResponseDetails(response, "shouldRejectIfInsufficientBalance");

        assertClientErrorWithKeywords(response, "requested amount is not available");
    }

    /**
     * Validation: invalid account identifiers should return a client error.
     */
    @Test(dependsOnMethods = "loginAsAdmin", dataProvider = "excelData", dataProviderClass = org.banking.utilities.ExcelDataProvider.class)
    public void shouldRejectInvalidAccounts(java.util.Map<String, String> data) {
        String from = data.getOrDefault("fromAccount", "0000");
        String to = data.getOrDefault("toAccount", "9999");
        String amount = data.getOrDefault("amount", "100");

        APIResponse response = sendFundTransfer(from, to, amount);

        APIRequestUtility.logResponseDetails(response, "shouldRejectInvalidAccounts");

        assertClientErrorWithKeywords(response, "invalid", "not found", "account");
    }

    // -------------------- Helper methods --------------------

    /**
     * Sends a fund transfer request using the authorized API context.
     */
    private APIResponse sendFundTransfer(String fromAccount, String toAccount, String amount) {
        Map<String, String> body = new HashMap<>();
        body.put("fromAccount", fromAccount);
        body.put("toAccount", toAccount);
        body.put("amount", amount);

        return apiReqContObj.post(FUND_TRANSFER_ENDPOINT, APIRequestUtility.createRequestOptions(token, body));
    }

    /**
     * Asserts that the response indicates a client/server error and contains at least one of the provided keywords.
     */
    private void assertClientErrorWithKeywords(APIResponse response, String... keywords) {
        Assert.assertFalse(response.ok(), "Expected request to fail for invalid input");
        Assert.assertTrue(response.status() >= 400, "Expected HTTP 4xx/5xx status for invalid request");

        String bodyText = response.text().toLowerCase();
        boolean anyMatch = false;
        for (String kw : keywords) {
            if (bodyText.contains(kw.toLowerCase())) {
                anyMatch = true;
                break;
            }
        }

        Assert.assertTrue(anyMatch, "Response must include one of the expected error keywords: " + String.join(", ", keywords));
    }
}


