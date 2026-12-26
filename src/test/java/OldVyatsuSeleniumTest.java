import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class OldVyatsuSeleniumTest {
    private WebDriver webDriver;

    @BeforeEach
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--unsafely-treat-insecure-origin-as-secure=http://old.vyatsu.ru"
        );

        webDriver = new ChromeDriver(options);
        String url = "https://old.vyatsu.ru";
        webDriver.get(url);
    }

    @Test
    public void titleTest() {
        assertEquals("Официальный сайт ВятГУ", webDriver.getTitle());
    }

    @Test
    public void educationOrganisationInformationTest() {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement firstLi = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id=\"jsddm\"]/li[1]")));

        Actions action = new Actions(webDriver);
        action.moveToElement(firstLi).perform();

        WebElement targetMenuItem = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[@id=\"jsddm\"]/li[1]//ul//a[contains(., \"Образовательные стандарты\")]")));
        ((JavascriptExecutor) webDriver).executeScript("arguments[0].click();", targetMenuItem);

        wait.until(ExpectedConditions.titleContains("Образовательные стандарты"));
        assertEquals("Сведения об ОО Образовательные стандарты и требования", webDriver.getTitle());
    }

    @Test
    public void vacationTest() {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement search = wait.until(ExpectedConditions.elementToBeClickable(By.name("query")));
        search.sendKeys("отпуск");
        search.submit();

        wait.until(ExpectedConditions.urlContains("/search/"));

        WebElement columnCenter = webDriver.findElement(By.className("column-center"));
        List<WebElement> results = columnCenter.findElements(By.xpath("./*[following-sibling::*[contains(concat(' ', normalize-space(@class), ' '), ' pager ')]]"));

        assertFalse(results.isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Некорректный email, invalid-email",
            "Занятый email, test@example.com",
            "Новый email, NEW"
    })
    public void newsTest(String testName, String testEmail) {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement student = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(normalize-space(.), 'Студенту')]")));

        student.click();

        wait.until(ExpectedConditions.urlContains("studentu-1"));

        WebElement subscription = webDriver.findElement(By.className("subscription"));

        WebElement email = subscription.findElement(By.name("email"));

        if (testEmail.equals("NEW")) {
            testEmail = "vyatsu" + ThreadLocalRandom.current().nextInt(100000, 1000000)
                    + System.currentTimeMillis() + "@example.com";
        }

        email.clear();
        email.sendKeys(testEmail);

        WebElement button = subscription.findElement(By.className("submit"));
        button.click();

        wait.until(ExpectedConditions.urlContains("/subscription/add"));

        String result = webDriver.findElement(By.tagName("body")).getText();

        System.out.println("Сценарий: " + testName);
        System.out.println("Email: " + testEmail);
        System.out.println("Результат: " + result);

        assertFalse(result.isBlank());
    }

    @AfterEach
    public void quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}
