package QKART_TESTNG;

import QKART_TESTNG.pages.Checkout;
import QKART_TESTNG.pages.Home;
import QKART_TESTNG.pages.Login;
import QKART_TESTNG.pages.Register;
import QKART_TESTNG.pages.SearchResult;

import static org.testng.Assert.*;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.BrowserType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.annotations.Test;

public class QKART_Tests {

    static RemoteWebDriver driver;
    public static String lastGeneratedUserName;


    @BeforeSuite(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        // Launch Browser using Zalenium
        final DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName(BrowserType.CHROME);
        driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);
        System.out.println("createDriver()");
    }

    /*
     * Testcase01: Verify a new user can successfully register
     */
    @Test(description = "Verify registration happens correctly", priority = 1,
            groups = {"Sanity_test"})
    @Parameters({"TC1_Username", "TC1_Password"})
    public void TestCase01(@Optional("testUser") String TC1_Username,
            @Optional("abc@123") String TC1_Password) throws InterruptedException {
        Boolean status;
        logStatus("Start TestCase", "Test Case 1: Verify User Registration", "DONE");

        // Visit the Registration page and register a new user
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();

        // REPLACED: Hardcoded strings are now the parameterized variables
        status = registration.registerUser(TC1_Username, TC1_Password, true);
        assertTrue(status, "Failed to register new user");

        // Save the last generated username
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Visit the login page and login with the previously registered user
        Login login = new Login(driver);
        login.navigateToLoginPage();

        // REPLACED: Using the generated username and the parameterized password
        status = login.PerformLogin(lastGeneratedUserName, TC1_Password);
        logStatus("Test Step", "User Perform Login: ", status ? "PASS" : "FAIL");
        assertTrue(status, "Failed to login with registered user");

        // Visit the home page and log out the logged in user
        Home home = new Home(driver);
        status = home.PerformLogout();

        logStatus("End TestCase", "Test Case 1: Verify user Registration : ",
                status ? "PASS" : "FAIL");
    }

    @Test(description = "Verify re-registering an already registered user fails", priority = 2,
            groups = {"Sanity_test"})
    public void TestCase02() throws InterruptedException {
        Boolean status;
        logStatus("Start Testcase",
                "Test Case 2: Verify User Registration with an existing username ", "DONE");

        // Visit the Registration page and register a new user
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();

        // Attempt initial registration
        status = registration.registerUser("testUser", "abc@123", true);
        logStatus("Test Step", "User Registration : ", status ? "PASS" : "FAIL");

        // ASSERTION 1: The first registration must succeed to test the duplicate scenario
        Assert.assertTrue(status,
                "Initial registration failed; cannot proceed with duplicate check.");

        // Save the last generated username
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Visit the Registration page and try to register using the previously registered
        // credentials
        registration.navigateToRegisterPage();
        status = registration.registerUser(lastGeneratedUserName, "abc@123", false);

        // ASSERTION 2: The second registration attempt must fail
        Assert.assertFalse(status, "Bug: Existing user was able to re-register!");

        logStatus("End TestCase", "Test Case 2: Verify user Registration : ",
                status ? "FAIL" : "PASS");
    }

    @Test(description = "Verify the functionality of search text box", priority = 3,
            groups = {"Sanity_test"})
    public void TestCase03() throws InterruptedException {
        logStatus("TestCase 3", "Start test case : Verify functionality of search box ", "DONE");
        boolean status;

        // Visit the home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Search for the "yonex" product
        status = homePage.searchForProduct("YONEX");

        // ASSERTION 1: Verify the search operation was successful
        Assert.assertTrue(status, "Test Case Failure. Unable to search for given product");
        Thread.sleep(3000);

        // Fetch the search results
        List<WebElement> searchResults = homePage.getSearchResults();

        // ASSERTION 2: Verify the search results are available
        Assert.assertTrue(searchResults.size() > 0,
                "Test Case Failure. There were no results for the given search string");

        for (WebElement webElement : searchResults) {
            // Create a SearchResult object from the parent element
            SearchResult resultelement = new SearchResult(webElement);

            // Verify that all results contain the searched text
            String elementText = resultelement.getTitleofResult();

            // ASSERTION 3: Verify each result contains "YONEX"
            Assert.assertTrue(elementText.toUpperCase().contains("YONEX"),
                    "Test Case Failure. Test Results contains un-expected values: " + elementText);
        }

        logStatus("Step Success", "Successfully validated the search results ", "PASS");

        // Search for invalid product
        status = homePage.searchForProduct("Gesundheit");
        Thread.sleep(3000);

        // ASSERTION 4: Verify the search operation executed successfully for the invalid keyword
        Assert.assertTrue(status,
                "Test Case Failure. Failed to execute search for invalid keyword");

        // Verify no search results are found
        searchResults = homePage.getSearchResults();

        // ASSERTION 5: Verify the result list is completely empty
        Assert.assertEquals(searchResults.size(), 0,
                "Test Case Fail. Expected: no results , actual: Results were available");

        // ASSERTION 6: Verify the "No products found" message is displayed
        Assert.assertTrue(homePage.isNoResultFound(),
                "Test Case Failure. 'No products found' message is not displayed");

        logStatus("TestCase 3",
                "Test Case PASS. Verified that no search results were found for the given text",
                "PASS");
    }

    @Test(description = "Verify the existence of size chart for certain items and validate contents of size chart",
            priority = 4, groups = {"Regression_Test"})
    public void TestCase04() throws InterruptedException {
        logStatus("TestCase 4", "Start test case : Verify the presence of size Chart", "DONE");
        boolean status = false;

        // Visit home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Search for product and get card content element of search results
        status = homePage.searchForProduct("Running Shoes");
        Assert.assertTrue(status, "Test Case Failure. Unable to search for given product");

        // Adding a wait here to prevent the sync issue from earlier!
        Thread.sleep(3000);

        List<WebElement> searchResults = homePage.getSearchResults();
        Assert.assertTrue(searchResults.size() > 0,
                "Test Case Failure. No search results found for 'Running Shoes'");

        // Create expected values
        List<String> expectedTableHeaders = Arrays.asList("Size", "UK/INDIA", "EU", "HEEL TO TOE");
        List<List<String>> expectedTableBody = Arrays.asList(Arrays.asList("6", "6", "40", "9.8"),
                Arrays.asList("7", "7", "41", "10.2"), Arrays.asList("8", "8", "42", "10.6"),
                Arrays.asList("9", "9", "43", "11"), Arrays.asList("10", "10", "44", "11.5"),
                Arrays.asList("11", "11", "45", "12.2"), Arrays.asList("12", "12", "46", "12.6"));

        // Verify size chart presence and content matching for each search result
        for (WebElement webElement : searchResults) {
            SearchResult result = new SearchResult(webElement);

            // ASSERTION 1: Verify if the size chart exists for the search result
            Assert.assertTrue(result.verifySizeChartExists(),
                    "Test Case Fail. Size Chart Link does not exist");
            logStatus("Step Success", "Successfully validated presence of Size Chart Link", "PASS");

            // ASSERTION 2: Verify if size dropdown exists
            status = result.verifyExistenceofSizeDropdown(driver);
            Assert.assertTrue(status, "Test Case Fail. Size drop down does not exist");
            logStatus("Step Success", "Validated presence of drop down", "PASS");

            // ASSERTION 3: Open the size chart
            Assert.assertTrue(result.openSizechart(), "Test Case Fail. Failure to open Size Chart");

            // ASSERTION 4: Verify if the size chart contents matches the expected values
            Assert.assertTrue(result.validateSizeChartContents(expectedTableHeaders,
                    expectedTableBody, driver),
                    "Failure while validating contents of Size Chart Link");
            logStatus("Step Success", "Successfully validated contents of Size Chart Link", "PASS");

            // ASSERTION 5: Close the size chart modal
            status = result.closeSizeChart(driver);
            Assert.assertTrue(status, "Test Case Fail. Failure to close Size Chart");
        }

        logStatus("TestCase 4", "End Test Case: Validated Size Chart Details", "PASS");
    }

    @Test(description = "Verify that a new user can add multiple products in to the cart and Checkout",
            priority = 5, groups = {"Sanity_test"})
    @Parameters({"TC5_ProductNameToSearchFor", "TC5_ProductNameToSearchFor2", "TC5_AddressDetails"})
    public void TestCase05(String TC5_ProductNameToSearchFor, String TC5_ProductNameToSearchFor2,
            String TC5_AddressDetails) throws InterruptedException {
        Boolean status;
        logStatus("Start TestCase", "Test Case 5: Verify Happy Flow of buying products", "DONE");

        // Go to the Register page
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();

        // Register a new user
        // (Keeping hardcoded credentials here as the requirement only specified the
        // products/address for TC5)
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration is successful
        Assert.assertTrue(status, "Test Case Failure. Happy Flow Test Failed during registration");

        // Save the username of the newly registered user
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Go to the login page
        Login login = new Login(driver);
        login.navigateToLoginPage();

        // Login with the newly registered user's credentials
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login is successful
        Assert.assertTrue(status, "User Perform Login Failed");

        // Go to the home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // REPLACED: Searching and adding the FIRST parameterized product
        status = homePage.searchForProduct(TC5_ProductNameToSearchFor);
        Assert.assertTrue(status, "Failed to execute search for " + TC5_ProductNameToSearchFor);
        Thread.sleep(3000);
        homePage.addProductToCart(TC5_ProductNameToSearchFor);

        // REPLACED: Searching and adding the SECOND parameterized product
        status = homePage.searchForProduct(TC5_ProductNameToSearchFor2);
        Assert.assertTrue(status, "Failed to execute search for " + TC5_ProductNameToSearchFor2);
        Thread.sleep(3000);
        homePage.addProductToCart(TC5_ProductNameToSearchFor2);

        // Click on the checkout button
        homePage.clickCheckout();

        // Add a new address on the Checkout page and select it
        Checkout checkoutPage = new Checkout(driver);

        // REPLACED: Using the parameterized address for both adding and selecting
        checkoutPage.addNewAddress(TC5_AddressDetails);
        checkoutPage.selectAddress(TC5_AddressDetails);

        // Place the order
        checkoutPage.placeOrder();

        // Wait for the URL to update after placing the order
        WebDriverWait wait = new WebDriverWait(driver, 30);
        wait.until(ExpectedConditions.urlToBe("https://qkart-qa-web.labs.crio.do/thanks"));

        // Check if placing order redirected to the Thanks page
        status = driver.getCurrentUrl().endsWith("/thanks");

        // ASSERTION 3: Verify successful order placement and redirection
        Assert.assertTrue(status,
                "Test Case Failure. User was not redirected to the thanks page after placing order");

        // Go to the home page
        homePage.navigateToHome();

        // Log out the user
        homePage.PerformLogout();

        logStatus("End TestCase", "Test Case 5: Happy Flow Test Completed : ", "PASS");
    }

    @Test(description = "Verify that the contents of the cart can be edited", priority = 6,
            groups = {"Regression_Test"})
    @Parameters({"TC6_ProductNameToSearch1", "TC6_ProductNameToSearch2"})
    public void TestCase06(String TC6_ProductNameToSearch1, String TC6_ProductNameToSearch2)
            throws InterruptedException {
        Boolean status;
        logStatus("Start TestCase", "Test Case 6: Verify that cart can be edited", "DONE");

        Home homePage = new Home(driver);
        Register registration = new Register(driver);
        Login login = new Login(driver);

        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration
        Assert.assertTrue(status, "User Perform Register Failed");

        lastGeneratedUserName = registration.lastGeneratedUsername;

        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login
        Assert.assertTrue(status, "User Perform Login Failed");

        homePage.navigateToHome();

        // REPLACED: Searching and adding the FIRST product using the XML parameter
        status = homePage.searchForProduct(TC6_ProductNameToSearch1);
        Assert.assertTrue(status, "Failed to execute search for " + TC6_ProductNameToSearch1);
        Thread.sleep(3000);
        homePage.addProductToCart(TC6_ProductNameToSearch1);

        // REPLACED: Searching and adding the SECOND product using the XML parameter
        status = homePage.searchForProduct(TC6_ProductNameToSearch2);
        Assert.assertTrue(status, "Failed to execute search for " + TC6_ProductNameToSearch2);
        Thread.sleep(3000);
        homePage.addProductToCart(TC6_ProductNameToSearch2);

        // REPLACED: Updating watch quantity using the parameter
        homePage.changeProductQuantityinCart(TC6_ProductNameToSearch1, 2);

        // REPLACED: Updating table lamp quantity using the parameter
        homePage.changeProductQuantityinCart(TC6_ProductNameToSearch2, 0);

        // REPLACED: Updating watch quantity again using the parameter
        homePage.changeProductQuantityinCart(TC6_ProductNameToSearch1, 1);

        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        // Address kept hardcoded as it was not specified as a parameter for TC6
        checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3");
        checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3");

        checkoutPage.placeOrder();

        try {
            WebDriverWait wait = new WebDriverWait(driver, 30);
            wait.until(ExpectedConditions.urlToBe("https://qkart-qa-web.labs.crio.do/thanks"));
        } catch (TimeoutException e) {
            // ASSERTION 3: Explicitly fail the test if the wait times out
            Assert.fail("Error while placing order: Timeout waiting for thanks page. "
                    + e.getMessage());
        }

        status = driver.getCurrentUrl().endsWith("/thanks");

        // ASSERTION 4: Verify URL redirection
        Assert.assertTrue(status,
                "Test Case Failure. User was not redirected to the thanks page after placing order");

        homePage.navigateToHome();
        homePage.PerformLogout();

        logStatus("End TestCase", "Test Case 6: Verify that cart can be edited: ", "PASS");
    }

    @Test(description = "Verify that insufficient balance error is thrown when the wallet balance is not enough",
            priority = 7, groups = {"Sanity_test"})
    @Parameters({"TC7_ProductName", "TC7_Qty"})
    public void TestCase07(String TC7_ProductName, int TC7_Qty) throws InterruptedException {
        Boolean status;
        logStatus("Start TestCase",
                "Test Case 7: Verify that insufficient balance error is thrown when the wallet balance is not enough",
                "DONE");

        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration
        Assert.assertTrue(status, "User Perform Registration Failed");

        lastGeneratedUserName = registration.lastGeneratedUsername;

        Login login = new Login(driver);
        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login
        Assert.assertTrue(status, "User Perform Login Failed");

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // REPLACED: Searching using the full product name parameter instead of just "Stylecon"
        status = homePage.searchForProduct(TC7_ProductName);

        // ASSERTION 3: Verify Search
        Assert.assertTrue(status, "Failed to execute search for " + TC7_ProductName);
        Thread.sleep(3000);

        // REPLACED: Adding product to cart using the parameter
        homePage.addProductToCart(TC7_ProductName);

        // REPLACED: Changing quantity using the Integer parameter (TC7_Qty)
        homePage.changeProductQuantityinCart(TC7_ProductName, TC7_Qty);

        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3");
        checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3");

        checkoutPage.placeOrder();
        Thread.sleep(3000);

        status = checkoutPage.verifyInsufficientBalanceMessage();

        // ASSERTION 4: Verify Insufficient Balance Message
        Assert.assertTrue(status,
                "Test Case Failure. Insufficient balance error message was not displayed");

        logStatus("End TestCase",
                "Test Case 7: Verify that insufficient balance error is thrown when the wallet balance is not enough: ",
                "PASS");
    }

    @Test(description = "Verify that a product added to a cart is available when a new tab is added",
            priority = 8, groups = {"Regression_Test"})
    public void TestCase08() throws InterruptedException {
        Boolean status = false;

        logStatus("Start TestCase",
                "Test Case 8: Verify that product added to cart is available when a new tab is opened",
                "DONE");

        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration
        Assert.assertTrue(status,
                "Test Case Failure. Registration failed before testing multi-tab cart sync");

        lastGeneratedUserName = registration.lastGeneratedUsername;

        Login login = new Login(driver);
        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login
        Assert.assertTrue(status, "User Perform Login Failed");

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        status = homePage.searchForProduct("YONEX");
        // ASSERTION 3: Verify Search
        Assert.assertTrue(status, "Failed to execute search for YONEX");
        Thread.sleep(3000);

        homePage.addProductToCart("YONEX Smash Badminton Racquet");

        String currentURL = driver.getCurrentUrl();

        // Open a new tab by clicking a link that opens in a new window/tab
        driver.findElement(By.linkText("Privacy policy")).click();
        Set<String> handles = driver.getWindowHandles();
        driver.switchTo().window(handles.toArray(new String[handles.size()])[1]);

        // Navigate to the QKart home page in the new tab
        driver.get(currentURL);
        Thread.sleep(2000);

        List<String> expectedResult = Arrays.asList("YONEX Smash Badminton Racquet");
        status = homePage.verifyCartContents(expectedResult);

        // ASSERTION 4: Verify Cart Contents in New Tab
        Assert.assertTrue(status,
                "Test Case Failure. Product added to cart is not available in the new tab");

        // Close the new tab and switch back to the original one
        driver.close();
        driver.switchTo().window(handles.toArray(new String[handles.size()])[0]);

        logStatus("End TestCase",
                "Test Case 8: Verify that product added to cart is available when a new tab is opened",
                "PASS");
    }

    @Test(description = "Verify that privacy policy and about us links are working fine",
            priority = 9, groups = {"Regression_Test"})
    public void TestCase09() throws InterruptedException {
        Boolean status = false;

        logStatus("Start TestCase",
                "Test Case 09: Verify that the Privacy Policy, About Us are displayed correctly ",
                "DONE");

        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration
        Assert.assertTrue(status,
                "Test Case Failure. Registration failed before testing footer links");

        lastGeneratedUserName = registration.lastGeneratedUsername;

        Login login = new Login(driver);
        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login
        Assert.assertTrue(status, "User Perform Login Failed");

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        String basePageURL = driver.getCurrentUrl();

        driver.findElement(By.linkText("Privacy policy")).click();

        // ASSERTION 3: Verify parent page URL didn't change
        Assert.assertEquals(driver.getCurrentUrl(), basePageURL,
                "Verifying parent page url didn't change on privacy policy link click failed");

        Set<String> handles = driver.getWindowHandles();
        driver.switchTo().window(handles.toArray(new String[handles.size()])[1]);
        WebElement PrivacyPolicyHeading =
                driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/h2"));

        // ASSERTION 4: Verify Privacy Policy Heading in new tab
        Assert.assertEquals(PrivacyPolicyHeading.getText(), "Privacy Policy",
                "Verifying new tab opened has Privacy Policy page heading failed");

        driver.switchTo().window(handles.toArray(new String[handles.size()])[0]);
        driver.findElement(By.linkText("Terms of Service")).click();

        handles = driver.getWindowHandles();
        driver.switchTo().window(handles.toArray(new String[handles.size()])[2]);
        WebElement TOSHeading = driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/h2"));

        // ASSERTION 5: Verify Terms of Service Heading in new tab
        Assert.assertEquals(TOSHeading.getText(), "Terms of Service",
                "Verifying new tab opened has Terms Of Service page heading failed");

        // Clean up tabs
        driver.close(); // Closes tab 2
        driver.switchTo().window(handles.toArray(new String[handles.size()])[1]).close(); // Closes
                                                                                          // tab 1
        driver.switchTo().window(handles.toArray(new String[handles.size()])[0]); // Back to main
                                                                                  // tab

        logStatus("End TestCase",
                "Test Case 9: Verify that the Privacy Policy, About Us are displayed correctly ",
                "PASS");
    }

    @Test(description = "Verify that the contact us dialog works fine", priority = 10,
            groups = {"Regression_Test"})
    public void TestCase10() throws InterruptedException {
        logStatus("Start TestCase",
                "Test Case 10: Verify that contact us option is working correctly ", "DONE");

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        driver.findElement(By.xpath("//*[text()='Contact us']")).click();

        WebElement name = driver.findElement(By.xpath("//input[@placeholder='Name']"));
        name.sendKeys("crio user");
        WebElement email = driver.findElement(By.xpath("//input[@placeholder='Email']"));
        email.sendKeys("criouser@gmail.com");
        WebElement message = driver.findElement(By.xpath("//input[@placeholder='Message']"));
        message.sendKeys("Testing the contact us page");

        WebElement contactUs = driver.findElement(By.xpath(
                "/html/body/div[2]/div[3]/div/section/div/div/div/form/div/div/div[4]/div/button"));
        contactUs.click();

        try {
            WebDriverWait wait = new WebDriverWait(driver, 30);
            boolean isClosed = wait.until(ExpectedConditions.invisibilityOf(contactUs));

            // ASSERTION 1: Verify the dialog successfully submitted and closed
            Assert.assertTrue(isClosed,
                    "Test Case Failure. Contact Us dialog did not close after submission");
        } catch (TimeoutException e) {
            Assert.fail("Test Case Failure. Timeout waiting for Contact Us dialog to close");
        }

        logStatus("End TestCase",
                "Test Case 10: Verify that contact us option is working correctly ", "PASS");
    }

    @Test(description = "Ensure that the Advertisement Links on the QKART page are clickable",
            priority = 11, groups = {"Sanity_test"})
    public void TestCase11() throws InterruptedException {
        Boolean status = false;
        logStatus("Start TestCase",
                "Test Case 11: Ensure that the links on the QKART advertisement are clickable",
                "DONE");

        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);

        // ASSERTION 1: Verify Registration
        Assert.assertTrue(status, "Test Case Failure. Registration failed before testing ads");

        lastGeneratedUserName = registration.lastGeneratedUsername;

        Login login = new Login(driver);
        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, "abc@123");

        // ASSERTION 2: Verify Login
        Assert.assertTrue(status, "User Perform Login Failed");

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        status = homePage.searchForProduct("YONEX Smash Badminton Racquet");
        Assert.assertTrue(status, "Failed to execute search");
        Thread.sleep(3000);

        homePage.addProductToCart("YONEX Smash Badminton Racquet");
        homePage.changeProductQuantityinCart("YONEX Smash Badminton Racquet", 1);
        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        checkoutPage.addNewAddress("Addr line 1  addr Line 2  addr line 3");
        checkoutPage.selectAddress("Addr line 1  addr Line 2  addr line 3");
        checkoutPage.placeOrder();
        Thread.sleep(3000);

        String currentURL = driver.getCurrentUrl();

        List<WebElement> Advertisements = driver.findElements(By.xpath("//iframe"));

        // ASSERTION 3: Verify the correct number of ads are loaded
        Assert.assertEquals(Advertisements.size(), 3,
                "Verify that 3 Advertisements are available failed");

        WebElement Advertisement1 =
                driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[1]"));
        driver.switchTo().frame(Advertisement1);
        driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
        driver.switchTo().parentFrame();

        // ASSERTION 4: Verify Ad 1 is clickable by checking if the URL changed
        Assert.assertNotEquals(driver.getCurrentUrl(), currentURL,
                "Verify that Advertisement 1 is clickable failed");

        driver.get(currentURL);
        Thread.sleep(3000);

        WebElement Advertisement2 =
                driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[2]"));
        driver.switchTo().frame(Advertisement2);
        driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
        driver.switchTo().parentFrame();

        // ASSERTION 5: Verify Ad 2 is clickable by checking if the URL changed
        Assert.assertNotEquals(driver.getCurrentUrl(), currentURL,
                "Verify that Advertisement 2 is clickable failed");

        logStatus("End TestCase",
                "Test Case 11:  Ensure that the links on the QKART advertisement are clickable",
                "PASS");
    }


    @AfterSuite
    public static void quitDriver() {
        System.out.println("quit()");
        driver.quit();
    }

    public static void logStatus(String type, String message, String status) {

        System.out.println(String.format("%s |  %s  |  %s | %s",
                String.valueOf(java.time.LocalDateTime.now()), type, message, status));
    }

    public static void takeScreenshot(WebDriver driver, String screenshotType, String description) {
        try {
            File theDir = new File("/screenshots");
            if (!theDir.exists()) {
                theDir.mkdirs();
            }
            String timestamp = String.valueOf(java.time.LocalDateTime.now());
            String fileName = String.format("screenshot_%s_%s_%s.png", timestamp, screenshotType,
                    description);
            TakesScreenshot scrShot = ((TakesScreenshot) driver);
            File SrcFile = scrShot.getScreenshotAs(OutputType.FILE);
            File DestFile = new File("screenshots/" + fileName);
            FileUtils.copyFile(SrcFile, DestFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

