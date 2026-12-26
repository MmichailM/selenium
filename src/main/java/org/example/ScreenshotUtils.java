package org.example;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ScreenshotUtils {
    public static void save(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }

        try {
            Path dir = Path.of("screenshots");
            Files.createDirectories(dir);

            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path target = dir.resolve(name + ".png");
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        }

        catch (IOException | WebDriverException e) {
            System.err.println("Не удалось сохранить скриншот: " + e.getMessage());
        }
    }
}