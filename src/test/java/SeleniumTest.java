import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class SeleniumTest {
    private WebDriver webDriver;
    private final String url = "https://old.vyatsu.ru";

    @Before
    public void setup() {
        webDriver = new ChromeDriver();
    }

    @Test
    public void titleTest() {
        webDriver.get(url);
        Assert.assertEquals(webDriver.getTitle(), "Официальный сайт ВятГУ");
    }

    @After
    public void quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}
