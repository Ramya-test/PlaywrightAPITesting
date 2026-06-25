package org.banking.utilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import org.banking.constants.TestConstants;

import java.util.Map;

/**
 * Utility class to handle common API request operations.
 * Reduces code duplication and centralizes request/response handling logic.
 */
public class APIRequestUtility {

    /**
     * Creates RequestOptions with authorization and content-type headers.
     *
     * @param token The bearer token for authorization
     * @param data  The request body data
     * @return Configured RequestOptions object
     */
    public static RequestOptions createRequestOptions(String token, Map<String, String> data) {
        return createRequestOptions(token, data, true);
    }

    /**
     * Creates RequestOptions with custom header configuration.
     *
     * @param token              The bearer token for authorization
     * @param data               The request body data
     * @param includeContentType Whether to include Content-Type header
     * @return Configured RequestOptions object
     */
    public static RequestOptions createRequestOptions(String token, Map<String, String> data, 
                                                      boolean includeContentType) {
        RequestOptions options = RequestOptions.create()
                .setData(data)
                .setHeader(TestConstants.AUTHORIZATION_HEADER, 
                          TestConstants.BEARER_PREFIX + token);
        
        if (includeContentType) {
            options.setHeader(TestConstants.CONTENT_TYPE_HEADER, 
                            TestConstants.APPLICATION_JSON);
        }
        
        return options;
    }

    /**
     * Creates RequestOptions with only authorization header (for GET requests).
     *
     * @param token The bearer token for authorization
     * @return Configured RequestOptions object
     */
    public static RequestOptions createGetRequestOptions(String token) {
        return RequestOptions.create()
                .setHeader(TestConstants.AUTHORIZATION_HEADER, 
                          TestConstants.BEARER_PREFIX + token);
    }

    /**
     * Creates RequestOptions for login endpoint without authorization.
     *
     * @param data The login credentials
     * @return Configured RequestOptions object
     */
    public static RequestOptions createLoginRequestOptions(Map<String, String> data) {
        return RequestOptions.create()
                .setData(data)
                .setHeader(TestConstants.CONTENT_TYPE_HEADER, 
                          TestConstants.APPLICATION_JSON);
    }

    /**
     * Parses API response and extracts specific field value.
     *
     * @param response The APIResponse object
     * @param fieldName The field name to extract
     * @return The field value as String
     */
    public static String getStringFieldFromResponse(APIResponse response, String fieldName) {
        JsonObject jsonObj = JsonParser.parseString(response.text()).getAsJsonObject();
        return jsonObj.get(fieldName).getAsString();
    }

    /**
     * Parses API response and extracts specific field value as Integer.
     *
     * @param response The APIResponse object
     * @param fieldName The field name to extract
     * @return The field value as Integer
     */
    public static Integer getIntegerFieldFromResponse(APIResponse response, String fieldName) {
        JsonObject jsonObj = JsonParser.parseString(response.text()).getAsJsonObject();
        return jsonObj.get(fieldName).getAsInt();
    }

    /**
     * Parses the entire API response into a JsonObject.
     *
     * @param response The APIResponse object
     * @return JsonObject representation of the response
     */
    public static JsonObject parseResponse(APIResponse response) {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }

    /**
     * Logs API response details (status, statusText, response body).
     *
     * @param response The APIResponse object
     * @param testName The name of the test method
     */
    public static void logResponseDetails(APIResponse response, String testName) {
        System.out.println("\n========== " + testName + " ==========");
        System.out.println("Status Code: " + response.status());
        System.out.println("Status Text: " + response.statusText());
        System.out.println("Response Body: " + response.text());
        System.out.println("Success: " + response.ok());
        System.out.println("=======================================\n");
    }

    /**
     * Logs extracted field value.
     *
     * @param fieldName The name of the field
     * @param value     The value to log
     */
    public static void logFieldValue(String fieldName, Object value) {
        System.out.println(fieldName + " = " + value);
    }
}

