package tests;


import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;


import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

public class TravelInsuranceTest {


    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofMillis(500L));
    }

    @Test
    public void travelInsurancePurchaseFlow() {
        // 1. Open website
        openWebsite("https://digital.harel-group.co.il/travel-policy");

        // 2. Click 'First time purchase'
        WebElement firstPurchaseBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'לרכישה בפעם הראשונה')]")));
        firstPurchaseBtn.click();

        // 3. Choose a continent (Europe for example)
        WebElement europeOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(text(),'אירופה')]")));
        europeOption.click();

        // 4. Click 'Next to select travel dates'
        WebElement nextToDatesBtn = driver.findElement(By.xpath("//button[contains(.,'הלאה לבחירת תאריכי הנסיעה')]"));
        nextToDatesBtn.click();

        //  5. Select dynamic dates
        //calculate dates
        LocalDate today = LocalDate.now();
        LocalDate departureDate = today.plusDays(7);  // 7 days from current day
        LocalDate returnDate = departureDate.plusDays(30); // 30 days from departure date
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            //departure date
            pickDate("travel_start_date", departureDate, dateFormatter);

            //return date
            pickDate("travel_end_date", returnDate, dateFormatter);

        } catch (Exception e) {
            e.printStackTrace();
        }

        // 6. Verify total days is correct
        isTotalDatesCorrect(31);

        // 7. Click 'Next to passengers details'
        WebElement nextToPassengers = driver.findElement(By.xpath("//button[contains(.,'הלאה לפרטי הנוסעים')]"));
        nextToPassengers.click();

        // 8. Verify passengers page loaded
        WebElement passengersHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'נשמח להכיר את הנוסעים שנבטח הפעם')]")));
        Assert.assertTrue(passengersHeader.isDisplayed(), "Passengers details page did not open!");
    }

    private void isTotalDatesCorrect(int expectedTotalDays) {
        WebElement totalDaysElem = driver.findElement(By.className("jss219"));
        String daysText = totalDaysElem.getText().replaceAll("[^0-9]", "");
        int totalDays = Integer.parseInt(daysText);
        Assert.assertEquals(totalDays, expectedTotalDays, "Total days count is incorrect!");
    }

    private void openWebsite(String url) {
        driver.get(url);
    }

    private void pickDate(String fieldId, LocalDate date, DateTimeFormatter formatter) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(By.id(fieldId)));
        field.click(); // open Date Picker

        String buttonSelector = String.format("button[data-hrl-bo='%s']", date.format(formatter));

        // check if the date is exist, or next until find
        while (driver.findElements(By.cssSelector(buttonSelector)).isEmpty()) {
            WebElement nextMonthButton = driver.findElement(By.cssSelector("button[aria-label='לעבור לחודש הבא']"));
            nextMonthButton.click();
        }

        WebElement dateButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(buttonSelector)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateButton);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
