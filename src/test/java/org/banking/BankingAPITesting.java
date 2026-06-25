package org.banking;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.banking.base.MyBaseAPITest;
import org.banking.constants.MyConstant;
import org.banking.utilities.MyBankingUtilities;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

public class BankingAPITesting extends MyBaseAPITest {

    String token;

    @BeforeClass
    public void setUp() {
        playwrightObj = Playwright.create();
        apiRequestContextObj = playwrightObj.request().newContext(new APIRequest.NewContextOptions().setBaseURL(MyConstant.BASE_URL));
    }

    @Test
    public void adminLogin() {
        Map<String, String> body = new HashMap<>();
        body.put("emailId", MyConstant.EMAIL_ID);
        body.put("password", MyConstant.PASSWORD);
        APIResponse apiResponseObj = apiRequestContextObj.post(MyConstant.LOGIN_URL, RequestOptions.create().setData(body).setHeader("Content-Type", "application/json"));
        JsonObject jsonObj = JsonParser.parseString(apiResponseObj.text()).getAsJsonObject();
        System.out.println(jsonObj);
        token = jsonObj.get("access_token").getAsString();
        System.out.println("Access Token: " + token);
        MyBankingUtilities.logTestResponse(apiResponseObj, "Admin Login");
    }


    @Test(dependsOnMethods = "adminLogin")
    public void depositAmount() {
        Map<String, String> body = MyBankingUtilities.buildBodyOfDepositMethod( MyConstant.ACCTID);
        APIResponse apiResponseObj = apiRequestContextObj.post("/transactions", RequestOptions.create().setData(body).setHeader("Authorization", "Bearer " + token).setHeader("Content-Type", "application/json"));
        JsonObject jsonObj = MyBankingUtilities.parseResponseToJson(apiResponseObj);
        Assert.assertEquals(jsonObj.get("status").getAsString(), "COMPLETED", "Transaction status must be COMPLETED");
        MyBankingUtilities.logTestResponse(apiResponseObj, "Deposit Amount");

    }

    @Test(dependsOnMethods = "depositAmount")
    public  void getAccountDetails() {
        RequestOptions reqOpObj = RequestOptions.create().setHeader("Authorization", "Bearer " + token);
        APIResponse apiResponseObj = apiRequestContextObj.get("/accounts?accountNumber=0600140000081", reqOpObj);
        JsonObject jsonObj = MyBankingUtilities.parseResponseToJson(apiResponseObj);
        Double updatedAmount = jsonObj.get("availableBalance").getAsDouble();
        System.out.println("Updated Available Balance: " + updatedAmount);
        System.out.println(apiResponseObj.ok());
        MyBankingUtilities.logTestResponse(apiResponseObj, "Get Account Details");
    }

    @Test(dependsOnMethods = "getAccountDetails")
    public void withdrawAmount() {
        Map<String, String> body = new HashMap<>();
        body.put("accountId", MyConstant.ACCTID);
        body.put("amount", MyConstant.AMOUNT);
        body.put("description", MyConstant.WITHDRAWAL_DESCRIPTION);
        body.put("transactionType", MyConstant.WITHDRAW_TRANSACTION);
        APIResponse apiResponseObj = apiRequestContextObj.post("/transactions", RequestOptions.create().setData(body).setHeader("Authorization", "Bearer " + token).setHeader("Content-Type", "application/json"));
        JsonObject jsonObj =MyBankingUtilities.parseResponseToJson(apiResponseObj);
        Assert.assertEquals(jsonObj.get("status").getAsString(), "COMPLETED", "Transaction status must be COMPLETED");
        MyBankingUtilities.logTestResponse(apiResponseObj, "Withdraw Amount");
    }
}

