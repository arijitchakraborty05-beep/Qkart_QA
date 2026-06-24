package QKART_TESTNG;

import org.testng.ITestListener;
import org.testng.ITestResult;

public class QKART_Listener implements ITestListener {

    // 1. Captured when the @Test method starts
    @Override
    public void onTestStart(ITestResult result) {
        // result.getName() automatically fetches the name of the test (e.g., "TestCase01")
        System.out.println("Starting Test: " + result.getName());
        
        // Call your existing screenshot method
        // Note: Assuming 'driver' and 'takeScreenshot' are accessible from your test class
        QKART_Tests.takeScreenshot(QKART_Tests.driver, "StartTestCase", result.getName());
    }

    // 2. Captured ONLY when the @Test method finishes successfully
    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("Test Passed: " + result.getName());
        QKART_Tests.takeScreenshot(QKART_Tests.driver, "EndTestCase", result.getName());
    }

    // 3. Captured ONLY when the @Test method fails (Assertion failure or Exception)
    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("Test Failed: " + result.getName());
        QKART_Tests.takeScreenshot(QKART_Tests.driver, "FailedTestCase", result.getName());
        
        // Optional: You can also log the exact error message that caused the failure
        System.out.println("Reason for failure: " + result.getThrowable().getMessage());
    }

    // --- You can leave these other mandatory interface methods empty ---
    @Override
    public void onTestSkipped(ITestResult result) {}
    
    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}
    
    @Override
    public void onStart(org.testng.ITestContext context) {}
    
    @Override
    public void onFinish(org.testng.ITestContext context) {}
}