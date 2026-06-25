package org.banking.utilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import org.banking.constants.MyConstant;

import java.util.HashMap;
import java.util.Map;

public class MyBankingUtilities {
    public static JsonObject parseResponseToJson(APIResponse response){
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }

    public static void logTestResponse(APIResponse response, String testName){
        System.out.println("\n========== " + testName + " ==========");
        System.out.println("Status code " +response.status());
        System.out.println("Status Text " +response.statusText());
        System.out.println("Response Body " +response.text());
        System.out.println("Success " +response.ok());
        System.out.println("=======================================\n");
    }

    public static Map<String,String> buildBodyOfDepositMethod(String accountid){
        Map<String, String> body = new HashMap<>();
        body.put("accountId",accountid);
        body.put("amount", MyConstant.AMOUNT);
        body.put("description", MyConstant.DEPOSIT_DESCRIPTION);
        body.put("transactionType", MyConstant.DEPOSIT_TRANSACTION);
        return body;
    }

    public static Map<String,String> buildBodyOfAccountCreation(){
        Map<String,String> body = new HashMap<>();
        body.put("accountType",MyConstant.SAVINGS_ACCOUNT);
        body.put("userId",MyConstant.UserID);
        return body;
    }

    public static Map<String, String> buildBodyForLogin()
    {
        Map<String,String> body = new HashMap<>();
        body.put("emailId", MyConstant.EMAIL_ID);
        body.put("password", MyConstant.PASSWORD);
        return body;
    }

    public static Map<String,String> buildBodyForUpdateAccountDetails(){
        Map<String, String> body = new HashMap<>();
        body.put("accountStatus",MyConstant.ACCOUNTSTATUS);
        return body;
    }

    public static APIResponse sendRequest(APIRequestContext apiReqContextObj, Map<String, String> data, String endPoint, String token, Map<String,String> headers,String requestType){
        switch (requestType.toUpperCase()){
            case "GET":
                return apiReqContextObj.get(endPoint,RequestOptions.create().setHeader("Authorization","Bearer "+token));
            case "POST":
                return apiReqContextObj.post(endPoint,RequestOptions.create().setData(data).setHeader("Authorization","Bearer "+token).setHeader("Content-Type","application/json"));
            case "PUT":
                return apiReqContextObj.put(endPoint,RequestOptions.create().setData(data).setHeader("Authorization","Bearer "+token).setHeader("Content-Type","application/json"));
            case "PATCH":
                return apiReqContextObj.patch(endPoint,RequestOptions.create().setData(data).setHeader("Authorization","Bearer "+token).setHeader("Content-Type","application/json"));
            default:
                throw new IllegalArgumentException("Invalid request type: " +requestType);

        }
    }

}
