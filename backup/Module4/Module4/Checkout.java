package QKART_SANITY_LOGIN.Module4;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Checkout {
    RemoteWebDriver driver;
    String url = "https://qkart-qa-web.labs.crio.do/checkout";

    public Checkout(RemoteWebDriver driver) {
        this.driver = driver;
    }

    public void navigateToCheckout() {
        if (!this.driver.getCurrentUrl().equals(this.url)) {
            this.driver.get(this.url);
        }
    }

    /*
     * Return Boolean denoting the status of adding a new address
     */
    public Boolean addNewAddress(String addresString) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
    
            WebElement addNewBtn = driver.findElement(By.id("add-new-btn"));
            addNewBtn.click();
    
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//textarea[@placeholder='Enter your complete address']")
            ));
    
            WebElement addressInput = driver.findElement(
                    By.xpath("//textarea[@placeholder='Enter your complete address']")
            );
            addressInput.sendKeys(addresString);
    
            WebElement addAddressBtn = driver.findElement(By.xpath("//button[text()='Add']"));
            addAddressBtn.click();
    
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'address')]")
            ));
    
            return true;
    
        } catch (Exception e) {
            System.out.println("Exception occurred while entering address: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting the status of selecting an available address
     */
    public Boolean selectAddress(String addressToSelect) {
        try {
            
            /*
             * Iterate through all the address boxes to find the address box with matching
             * text, addressToSelect and click on it
             */
            List<WebElement> addressItems = driver.findElements(By.className("address-item"));

            String expected = addressToSelect.replace(" ", "");

            for (WebElement item : addressItems) {
                WebElement addressTextElement =item.findElement(By.tagName("p"));
                String actual = addressTextElement.getText().replace(" ", "");

                if (actual.contains(expected)) {
                    WebElement radioButton =
                            item.findElement(By.tagName("input"));

                    if (!radioButton.isSelected()) {
                        radioButton.click();
                    }
                    return true;
                }
            }
            System.out.println("Unable to find the given address");
            return false;
        } catch (Exception e) {
            System.out.println("Exception Occurred while selecting the given address: " + e.getMessage());
            return false;
        }

    }

    /*
     * Return Boolean denoting the status of place order action
     */
    // TODO: CRIO_TASK_MODULE_XPATH - M1_2 Update locators to use Xpath
    public Boolean placeOrder() {
        try {
            // Find the "PLACE ORDER" button and click on it
            List<WebElement> elements = driver.findElementsByXPath("//button[text()='PLACE ORDER']");
            for (WebElement element : elements) {
                if (element.getText().equals("PLACE ORDER")) {
                    element.click();
                    return true;
                }
            }
            return false;

        } catch (Exception e) {
            System.out.println("Exception while clicking on PLACE ORDER: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting if the insufficient balance message is displayed
     */
    public Boolean verifyInsufficientBalanceMessage() {
        try {
            
            String expected ="You do not have enough balance in your wallet for this purchase";
            WebElement message = driver.findElement(By.xpath("//*[contains(text(),'enough balance')]"));

            if (message.getText().trim().equals(expected)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            System.out.println("Exception while verifying insufficient balance message: " + e.getMessage());
            return false;
        }
    }
}

