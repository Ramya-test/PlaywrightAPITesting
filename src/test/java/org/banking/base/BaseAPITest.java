package org.banking.base;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import org.banking.constants.TestConstants;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;

/**
 * Base test class providing common setup and teardown operations.
 * All test classes should extend this class to ensure proper resource initialization and cleanup.
 * Follows the AAA pattern (Arrange, Act, Assert) and manages lifecycle of Playwright resources.
 */
public class BaseAPITest {

    protected Playwright playwrightObj;
    protected APIRequestContext apiReqContObj;
    protected String token;

    /**
     * Initializes Playwright and API request context before running tests.
     * This method is executed before each test class.
     */
    @BeforeClass
    public void setUp() {
        playwrightObj = Playwright.create();
        apiReqContObj = playwrightObj.request()
                .newContext(new APIRequest.NewContextOptions()
                        .setBaseURL(TestConstants.BASE_URL));
        System.out.println("✓ Test setup completed - Playwright and API context initialized");
    }

    /**
     * Cleans up resources after all tests in the class have executed.
     * Properly closes the API request context and Playwright instance.
     * This prevents resource leaks and memory issues.
     */
    @AfterClass
    public void tearDown() {
        if (apiReqContObj != null) {
            apiReqContObj.dispose();
            System.out.println("✓ API Request Context disposed");
        }
        if (playwrightObj != null) {
            playwrightObj.close();
            System.out.println("✓ Playwright instance closed");
        }
        System.out.println("✓ Test cleanup completed");
    }
}

