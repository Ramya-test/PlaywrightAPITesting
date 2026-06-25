package org.banking;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import org.banking.base.MyBaseAPITest;
import org.banking.constants.MyConstant;
import org.banking.utilities.MyBankingUtilities;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Objects;

public class AccountCreation extends MyBaseAPITest {
    String accountID;

    @BeforeClass
    public void setUp(){
        playwrightObj = Playwright.create();
        apiRequestContextObj=playwrightObj.request().newContext(new APIRequest.NewContextOptions().setBaseURL(MyConstant.BASE_URL));
    }
    @Test(dependsOnMethods = "loginAdmin")
    public void accountCreation(){
        APIResponse apiResponseObj = MyBankingUtilities.sendRequest(apiRequestContextObj,MyBankingUtilities.buildBodyOfAccountCreation(),MyConstant.ACCOUNTCREATIONURL,token,null,"POST");
       // APIResponse apiResponseObj = apiRequestContextObj.post("/accounts", RequestOptions.create().setData(MyBankingUtilities.buildBodyOfAccountCreation()).setHeader("Authorization","Bearer "+token).setHeader("Content-Type","application/json"));
        JsonObject jsonObject = MyBankingUtilities.parseResponseToJson(apiResponseObj);
        MyBankingUtilities.logTestResponse(apiResponseObj,"Account Creation");
        accountID=jsonObject.get("message").getAsString();
        Assert.assertEquals(apiResponseObj.status(),201,"Account creation status code must be 201");
    }

    @Test(dependsOnMethods = "accountCreation")
    public void depositAmount(){
        APIResponse apiResponse = MyBankingUtilities.sendRequest(apiRequestContextObj,MyBankingUtilities.buildBodyOfDepositMethod(accountID),MyConstant.TRANSACTIONURL,token,null,"POST");
        JsonObject jsonObject = MyBankingUtilities.parseResponseToJson(apiResponse);
        MyBankingUtilities.logTestResponse(apiResponse,"Deposit Amount");
        Assert.assertEquals(apiResponse.status(),200,"Deposit amount status code must be 200");
    }
    @Test(dependsOnMethods = "depositAmount")
    public void updateAccountDetails() {
        APIResponse apiResponse = MyBankingUtilities.sendRequest(apiRequestContextObj, MyBankingUtilities.buildBodyForUpdateAccountDetails(), MyConstant.GETACCOUNTDETAILSURL + accountID, token, null, "PATCH");
        JsonObject jsonObject = MyBankingUtilities.parseResponseToJson(apiResponse);
        MyBankingUtilities.logTestResponse(apiResponse, "Update Account Details");
        Assert.assertEquals(jsonObject.get("message").getAsString(), "Account updated successfully", "Account updated successfully");
    }
    @Test(dependsOnMethods = "updateAccountDetails")
    public void getAccountDetails(){
        APIResponse apiResponse = MyBankingUtilities.sendRequest(apiRequestContextObj,null,MyConstant.GETACCOUNTDETAILSURL+accountID,token,null,"GET");
        JsonObject jsonObject = MyBankingUtilities.parseResponseToJson(apiResponse);
        MyBankingUtilities.logTestResponse(apiResponse,"Get Account Details");
        Assert.assertEquals(jsonObject.get("accountStatus").getAsString(),"ACTIVE","Account status must be ACTIVE");
    }

    @AfterClass
    public void tearDown(){
        if(Objects.nonNull(apiRequestContextObj)){
            apiRequestContextObj.dispose();
            System.out.println("✓ API Request Context disposed");
        }
        if(Objects.nonNull(playwrightObj)){
            playwrightObj.close();
            System.out.println("✓ Playwright instance closed");
        }
    }
}
