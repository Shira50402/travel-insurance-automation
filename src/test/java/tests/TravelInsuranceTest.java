package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

//import org.testng.util.TimeUtils;
//import org.testng.util.TimeUtils.*;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.concurrent.TimeUnit;

public class TravelInsuranceTest {



    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
//        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        driver.manage().window().maximize();
//        wait = new WebDriverWait(driver, 15);
    }

    @Test
    public void travelInsurancePurchaseFlow() {
        // 1. Open website
        driver.get("https://digital.harel-group.co.il/travel-policy");

        // 2. Click 'First time purchase'
        WebElement firstPurchaseBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'לרכישה בפעם הראשונה')]")));
        firstPurchaseBtn.click();

        // 3. Choose a continent (Europe for example)
        WebElement europeOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(text(),'אירופה')]")));
        europeOption.click();

        // 4. Click 'Next to select travel dates'
        WebElement nextToDatesBtn = driver.findElement(By.xpath("//button[contains(.,'הלאה לבחירת תאריכי הנסיעה')]"));
        nextToDatesBtn.click();

        // 5. Select dynamic dates
//        LocalDate departureDate = LocalDate.now().plusDays(7);
//        LocalDate returnDate = departureDate.plusDays(30);
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//        WebElement departureInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("departureDate")));
//        departureInput.sendKeys(departureDate.format(formatter));
//
//        WebElement returnInput = driver.findElement(By.id("returnDate"));
//        returnInput.sendKeys(returnDate.format(formatter));

        // 6. Verify total days is correct
        WebElement totalDaysElem = driver.findElement(By.cssSelector(".trip-duration"));
        String daysText = totalDaysElem.getText().replaceAll("[^0-9]", "");
        int totalDays = Integer.parseInt(daysText);
        Assert.assertEquals(totalDays, 31, "Total days count is incorrect!");

        // 7. Click 'Next to passengers details'
        WebElement nextToPassengers = driver.findElement(By.xpath("//button[contains(.,'הלאה לפרטי הנוסעים')]"));
        nextToPassengers.click();

        // 8. Verify passengers page loaded
        WebElement passengersHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'פרטי הנוסעים')]")));
        Assert.assertTrue(passengersHeader.isDisplayed(), "Passengers details page did not open!");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
