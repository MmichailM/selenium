import org.example.ScreenshotOnFailureExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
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

import static org.example.ScreenshotUtils.save;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class OldVyatsuSeleniumTest {
    private WebDriver webDriver;

    @RegisterExtension
    final ScreenshotOnFailureExtension screenshotOnFailure =
            new ScreenshotOnFailureExtension(() -> webDriver);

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
        String title = webDriver.getTitle();

        save(webDriver, "old.vyatsu_title");

        assertEquals("Официальный сайт ВятГУ", title);
    }

    @Test
    public void educationOrganisationInformationTest() {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement firstLi = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id=\"jsddm\"]/li[1]")));

        save(webDriver, "old.vyatsu_getlist");

        Actions action = new Actions(webDriver);
        action.moveToElement(firstLi).perform();

        WebElement targetMenuItem = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[@id=\"jsddm\"]/li[1]//ul//a[contains(., \"Образовательные стандарты\")]")));
        ((JavascriptExecutor) webDriver).executeScript("arguments[0].click();", targetMenuItem);

        wait.until(ExpectedConditions.titleContains("Образовательные стандарты"));

        save(webDriver, "old.vyatsu_educationOrganisationInfo");

        String title = webDriver.getTitle();
        assertEquals("Сведения об ОО Образовательные стандарты и требования", title);
    }

    @Test
    public void vacationTest() {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement search = wait.until(ExpectedConditions.elementToBeClickable(By.name("query")));
        search.sendKeys("отпуск");

        save(webDriver, "old.vyatsu_searchInput");

        search.submit();

        wait.until(ExpectedConditions.urlContains("/search/"));

        save(webDriver, "old.vyatsu_searchDone");

        WebElement columnCenter = webDriver.findElement(By.className("column-center"));
        List<WebElement> results = columnCenter.findElements(By.xpath("./*[following-sibling::*[contains(concat(' ', normalize-space(@class), ' '), ' pager ')]]"));

        System.out.println("Найдено результатов по запросу «отпуск»: " + results.size());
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

        save(webDriver, "old.vyatsu_toStudent");

        student.click();

        wait.until(ExpectedConditions.urlContains("studentu-1"));

        save(webDriver, "old.vyatsu_toStudentPage");

        WebElement subscription = webDriver.findElement(By.className("subscription"));

        WebElement email = subscription.findElement(By.name("email"));

        if (testEmail.equals("NEW")) {
            testEmail = "vyatsu" + ThreadLocalRandom.current().nextInt(100000, 1000000)
                    + System.currentTimeMillis() + "@example.com";
        }

        email.clear();
        email.sendKeys(testEmail);

        save(webDriver, "old.vyatsu_emailInput");

        WebElement button = subscription.findElement(By.className("submit"));
        button.click();

        wait.until(ExpectedConditions.urlContains("/subscription/add"));

        save(webDriver, "old.vyatsu_subscriptionForm_" + String.join("_", testName.split(" ")));

        String result = webDriver.findElement(By.tagName("body")).getText();

        String message;
        if (result.contains("Неправильно введен e-mail")) {
            message = "Неправильно введен e-mail";
        }
        else if (result.contains("Указанный e-mail уже находится в базе данных")) {
            message = "Указанный e-mail уже находится в базе данных";
        }
        else if (result.contains("успешно добавлен в список рассылки новостей")) {
            message = "Адрес успешно добавлен в список рассылки";
        }
        else {
            message = "Получен ответ от сайта";
        }

        System.out.println("Сценарий: " + testName + ". " + message);

        assertFalse(result.isBlank());
    }

    @AfterEach
    public void quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}