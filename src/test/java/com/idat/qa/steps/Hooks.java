package com.idat.qa.steps;

import com.idat.qa.api.AccountApiClient;
import com.idat.qa.driver.DriverManager;
import com.idat.qa.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.nio.file.Path;

/**
 * Preparación y limpieza de cada escenario.
 * <p>
 * El navegador lo abre Serenity en el primer paso que lo usa (con ProjectDriverSource) y lo cierra al terminar el
 * escenario. El tipo de navegador lo define el runner que ejecuta el escenario (ChromeCucumberIT o EdgeCucumberIT).
 */
public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void startScenario(Scenario scenario) {
        context.setScenario(scenario);
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                String name = DriverManager.getBrowser() + "_" + scenario.getName().replaceAll("[^\\p{L}\\p{N}]+", "_");
                Path screenshot = ScreenshotUtil.capture(DriverManager.getDriver(), name);
                scenario.log("Captura de la falla: " + screenshot.toAbsolutePath());
            }
        } finally {
            // Las cuentas creadas por el escenario se eliminan por API, incluso si falló a mitad del flujo
            context.usersToDelete().forEach(AccountApiClient::deleteAccountIfExists);
        }
    }
}
