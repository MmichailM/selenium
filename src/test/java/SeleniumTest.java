import org.junit.After;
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

    }

    @After
    public void quit() {
        webDriver.close();
    }
}
