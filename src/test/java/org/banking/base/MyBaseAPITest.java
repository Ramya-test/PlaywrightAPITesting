package org.banking.base;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.banking.constants.MyConstant;
import org.banking.utilities.MyBankingUtilities;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Objects;

public class MyBaseAPITest {
    public Playwright playwrightObj;
    public APIRequestContext apiRequestContextObj;
    public static String  token;

    @BeforeClass
    public void setUp() {
        playwrightObj = Playwright.create();
        apiRequestContextObj = playwrightObj.request().newContext(new APIRequest.NewContextOptions().setBaseURL(MyConstant.BASE_URL));
    }

    @Test
    public void loginAdmin(){
        APIResponse apiResponseObj = apiRequestContextObj.post(MyConstant.LOGIN_URL, RequestOptions.create().setData(MyBankingUtilities.buildBodyForLogin()).setHeader("Content-Type","application/json"));
        JsonObject jsonObj = MyBankingUtilities.parseResponseToJson(apiResponseObj);
        token = jsonObj.get("access_token").getAsString();
        MyBankingUtilities.logTestResponse(apiResponseObj,"Admin Login");
    }

    @AfterClass
    public void tearDown() {
        if (Objects.nonNull(apiRequestContextObj)) {
            apiRequestContextObj.dispose();
        }
        if (Objects.nonNull(playwrightObj) ){
            playwrightObj.close();
        }
    }


}

