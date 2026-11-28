package com.idat.qa.driver;

import com.idat.qa.config.ConfigReader;
import net.thucydides.core.webdriver.DriverSource;
import org.openqa.selenium.WebDriver;

/**
 * Le indica a Serenity cómo crear el navegador del proyecto (configurado en serenity.conf como
 * webdriver.driver = provided).
 * <p>
 * Serenity llama a este método al inicio de cada escenario, asocia el navegador al hilo que ejecuta el escenario,
 * toma las capturas de pantalla de cada paso y lo cierra al terminar. La configuración del navegador
 * (opciones, headless, bloqueo de publicidad) sigue estando en DriverFactory.
 */
public class ProjectDriverSource implements DriverSource {

    @Override
    public WebDriver newDriver() {
        return DriverFactory.create(BrowserType.from(ConfigReader.get("browser")));
    }

    @Override
    public boolean takesScreenshots() {
        return true;
    }
}
