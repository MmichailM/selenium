package org.example;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.WebDriver;

import java.util.function.Supplier;

public class ScreenshotOnFailureExtension implements TestExecutionExceptionHandler,
        LifecycleMethodExecutionExceptionHandler {

    private final Supplier<WebDriver> driverSupplier;

    public ScreenshotOnFailureExtension(Supplier<WebDriver> driverSupplier) {
        this.driverSupplier = driverSupplier;
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context,
                                             Throwable throwable) throws Throwable {
        saveFailureScreenshot(context);
        throw throwable;
    }

    @Override
    public void handleBeforeEachMethodExecutionException(ExtensionContext context,
                                                         Throwable throwable) throws Throwable {
        saveFailureScreenshot(context);
        throw throwable;
    }

    @Override
    public void handleAfterEachMethodExecutionException(ExtensionContext context,
                                                        Throwable throwable) throws Throwable {
        saveFailureScreenshot(context);
        throw throwable;
    }

    private void saveFailureScreenshot(ExtensionContext context) {
        WebDriver driver = driverSupplier.get();
        if (driver == null) {
            return;
        }

        String className = context.getRequiredTestClass().getSimpleName();
        String testName = context.getDisplayName();
        String fileName = ("FAILED_" + className + "_" + testName)
                .replaceAll("[^\\p{L}\\p{N}._-]+", "_");

        ScreenshotUtils.save(driver, fileName);
    }
}