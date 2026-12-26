import org.example.ScreenshotOnFailureExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.example.ScreenshotUtils.save;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CdsVyatkaSeleniumTest {
    private WebDriver webDriver;

    @RegisterExtension
    final ScreenshotOnFailureExtension screenshotOnFailure =
            new ScreenshotOnFailureExtension(() -> webDriver);

    @BeforeEach
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--unsafely-treat-insecure-origin-as-secure=https://m.cdsvyatka.com"
        );

        webDriver = new ChromeDriver(options);
        String url = "https://m.cdsvyatka.com";
        webDriver.get(url);
    }

    @Test
    public void getBusCharacteristicsTest() {
        webDriver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        save(webDriver, "cdsvyatka_main_page");

        Select route = new Select(webDriver.findElement(By.id("id_MarshSelect")));

        List<WebElement> options = route.getOptions();
        int randomIndex = ThreadLocalRandom.current().nextInt(1, options.size());
        route.selectByIndex(randomIndex);

        save(webDriver, "cdsvyatka_chosen_route");

        WebElement mapButton = webDriver.findElement(By.id("id_buttonMap"));
        mapButton.click();

        wait.until(ExpectedConditions.titleContains("Маршруты: "));

        save(webDriver, "cdsvyatka_map");

        List<WebElement> buttons = webDriver.findElements(By.className("leaflet-control-button"));

        WebElement stopButton = buttons.stream()
                .filter(element -> "Показать/Скрыть остановки".equals(element.getAttribute("title")))
                .findFirst()
                .orElseThrow();

        stopButton.click();

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.className("leaflet-canvas-icon"), 0
        ));

        save(webDriver, "cdsvyatka_stops_off");

        List<WebElement> buses = webDriver.findElements(By.className("leaflet-canvas-icon"));

        randomIndex = ThreadLocalRandom.current().nextInt(buses.size());

        WebElement bus = buses.get(randomIndex);
        bus.click();

        WebElement popup = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("leaflet-popup"))
        );

        save(webDriver, "cdsvyatka_bus_info");

        String busInfo = popup.getText();

        System.out.println("Характеристики автобуса:");
        System.out.println(busInfo);

        assertTrue(busInfo.contains("Модель:"));
        assertTrue(busInfo.contains("Гос. номер:"));
        assertTrue(busInfo.contains("Состояние:"));

        assertFalse(popup.getText().isBlank());
    }

    @Test
    public void forecastTest() {
        webDriver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        Select route = new Select(webDriver.findElement(By.id("id_MarshSelect")));

        List<WebElement> options = route.getOptions();
        int randomIndex = ThreadLocalRandom.current().nextInt(1, options.size());

        List<String> oldStops = new ArrayList<>();

        wait.until(driver -> {
            try {
                Select stops = new Select(driver.findElement(By.id("id_StopSelect")));

                oldStops.clear();
                for (WebElement option : stops.getOptions()) {
                    oldStops.add(option.getAttribute("value"));
                }

                return true;
            }

            catch (StaleElementReferenceException e) {
                return false;
            }
        });

        route.selectByIndex(randomIndex);

        wait.until(driver -> {
            try {
                Select currentStops = new Select(driver.findElement(By.id("id_StopSelect")));

                List<String> newStops = new ArrayList<>();
                for (WebElement option : currentStops.getOptions()) {
                    newStops.add(option.getAttribute("value"));
                }

                return !newStops.equals(oldStops) && newStops.size() > 1;
            }

            catch (StaleElementReferenceException e) {
                return false;
            }
        });

        Select stops = new Select(webDriver.findElement(By.id("id_StopSelect")));

        options = stops.getOptions();
        randomIndex = ThreadLocalRandom.current().nextInt(1, options.size());
        stops.selectByIndex(randomIndex);

        save(webDriver, "cdsvyatka_chosen_stop");

        String stopName = options.get(randomIndex).getText().split("\\(код ")[0].trim();

        WebElement predictionButton = webDriver.findElement(By.id("id_buttonPrediction"));
        predictionButton.click();

        wait.until(ExpectedConditions.titleContains(stopName));

        save(webDriver, "cdsvyatka_predictions");

        List<WebElement> forecasts = webDriver.findElements(By.cssSelector("tbody tr"));

        if (forecasts.size() > 1) {
            WebElement forecast = forecasts.get(1);

            String time = forecast.findElement(By.className("minutes")).getText().trim();
            String busNumber = forecast.findElements(By.tagName("td")).get(3).getText().trim();

            System.out.println("Остановка: " + stopName);
            System.out.println("Номер автобуса: " + busNumber);
            System.out.println("Время ожидания: " + time);

            assertFalse(time.isBlank(), "Не указано время ожидания");
            assertFalse(busNumber.isBlank(), "Не указан госномер автобуса");
        }

        else {
            System.out.println("Для остановки «" + stopName + "» прогноз сейчас отсутствует.");
        }
    }

    @AfterEach
    public void quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}