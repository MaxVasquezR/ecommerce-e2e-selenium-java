package com.idat.qa.driver;

import com.idat.qa.config.ConfigReader;
import net.thucydides.core.webdriver.ThucydidesWebDriverSupport;
import org.openqa.selenium.WebDriver;

/**
 * Acceso al WebDriver del escenario en curso.
 * <p>
 * El navegador lo crea Serenity con ProjectDriverSource (que usa DriverFactory) y lo guarda por hilo,
 * así que cada escenario tiene su propio navegador. Serenity lo cierra al terminar el escenario.
 */
public final class DriverManager {

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = ThucydidesWebDriverSupport.getDriver();
        if (driver == null) {
            throw new IllegalStateException("Serenity no tiene un WebDriver para este hilo");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return ThucydidesWebDriverSupport.isDriverInstantiated();
    }

    public static BrowserType getBrowser() {
        return BrowserType.from(ConfigReader.get("browser"));
    }
}
