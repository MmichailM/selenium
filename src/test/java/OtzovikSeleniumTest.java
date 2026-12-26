import org.example.ScreenshotOnFailureExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.ScreenshotUtils.save;

public class OtzovikSeleniumTest {
    private WebDriver webDriver;

    @RegisterExtension
    final ScreenshotOnFailureExtension screenshotOnFailure =
            new ScreenshotOnFailureExtension(() -> webDriver);

    @BeforeEach
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--unsafely-treat-insecure-origin-as-secure=https://otzovik.com"
        );

        webDriver = new ChromeDriver(options);
        String url = "https://otzovik.com";
        webDriver.get(url);
    }

    @Test
    public void YandexTest() {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        List<WebElement> searches = webDriver.findElements(By.id("header-search-input"));

        WebElement search = null;

        for (WebElement element : searches) {
            if (element.isDisplayed() && element.isEnabled()) {
                search = element;
                break;
            }
        }

        save(webDriver, "otzovik_main_page");

        Assertions.assertNotNull(search);
        search.clear();
        search.sendKeys("яндекс");

        WebElement metro = wait.until(driver -> {
            List<WebElement> popups = driver.findElements(By.className("pi-popup"));

            for (WebElement popup : popups) {
                if (popup.isDisplayed()) {
                    List<WebElement> links = popup.findElements(By.className("popup-obj"));

                    for (WebElement link : links) {
                        if (link.isDisplayed() &&
                                link.getText().trim().equals("Yandex Metro - программа для Android")) {
                            return link;
                        }
                    }
                }
            }

            return null;
        });

        save(webDriver, "otzovik_yandex_search");

        metro.click();

        String expectedTitle = "Отзывы о Yandex Metro - программа для Android";
        wait.until(ExpectedConditions.titleIs(expectedTitle));
        wait.until(ExpectedConditions.urlContains(
                "/reviews/yandex_metro-karti_metro_ot_yandeks_dlya_android/"));

        save(webDriver, "otzovik_yandex_metro");

        Assertions.assertEquals(expectedTitle, webDriver.getTitle(),
                "Открылась неправильная страница");
        Assertions.assertTrue(Objects.requireNonNull(webDriver.getCurrentUrl()).contains(
                        "/reviews/yandex_metro-karti_metro_ot_yandeks_dlya_android/"),
                "Открыт неправильный адрес страницы");

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.tagName("body"), "Отзывов:"));

        String pageText = webDriver.findElement(By.tagName("body")).getText();
        Matcher matcher = Pattern.compile("Отзывов:\\s*(\\d+)").matcher(pageText);

        Assertions.assertTrue(matcher.find(),
                "Количество отзывов не отображается или имеет неверный формат");

        int reviewsCount = Integer.parseInt(matcher.group(1));
        Assertions.assertTrue(reviewsCount > 0,
                "Количество отзывов должно быть больше нуля");

        System.out.println("Количество отзывов: " + reviewsCount);
    }

    @Test
    public void writePartOfReview() {
        webDriver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        WebElement writeButton = webDriver.findElement(By.className("header-postreview-btn"));
        writeButton.click();

        wait.until(ExpectedConditions.urlContains("/postreview.php"));

        save(webDriver, "otzovik_search_page");

        WebElement input = webDriver.findElement(By.id("tproduct"));
        input.clear();
        input.sendKeys("Ботанический сад ВятГУ (Россия, Киров)");

        wait.until(driver ->
                driver.findElements(By.className("product-container"))
                        .stream()
                        .anyMatch(WebElement::isDisplayed)
        );

        WebElement product = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("product-container"))
        );

        List<WebElement> products = product.findElements(By.className("popup-obj"));

        WebElement garden = products.stream()
                .filter(element -> element.getText().trim().replaceAll("\\s+", " ")
                        .equals("Ботанический сад ВятГУ (Россия, Киров)"))
                .findFirst()
                .orElseThrow();

        save(webDriver, "otzovik_garden_search");

        garden.click();

        wait.until(ExpectedConditions.urlContains("pid=2285681"));

        save(webDriver, "otzovik_write_review_page");

        WebElement contentTitle = webDriver.findElement(By.id("content_title"));
        WebElement editorContent = webDriver.findElement(By.className("text_area_auto_height_ta"));
        WebElement pluses = webDriver.findElement(By.name("content_pros"));

        contentTitle.clear();
        contentTitle.sendKeys("Заголовок");

        editorContent.clear();
        editorContent.sendKeys("Минимум 20 слов");

        pluses.clear();
        pluses.sendKeys("плюсы");

        save(webDriver, "otzovik_write_review_done");

        WebElement previewButton = webDriver.findElement(By.id("previewbtn"));
        previewButton.click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.tagName("body"), "Обнаружены ошибки"
        ));

        save(webDriver, "otzovik_write_preview_page");

        String result = webDriver.findElement(By.tagName("body")).getText();

        int warningIndex = result.indexOf("ВНИМАНИЕ!");
        if (warningIndex >= 0) {
            result = result.substring(warningIndex);
            int okIndex = result.lastIndexOf("OK");
            if (okIndex >= 0) {
                result = result.substring(0, okIndex).trim();
            }
        }

        System.out.println(result);

        Assertions.assertTrue(result.contains("ВНИМАНИЕ!"));
        Assertions.assertTrue(result.contains("Обнаружены ошибки"));
    }

    @AfterEach
    public void quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}