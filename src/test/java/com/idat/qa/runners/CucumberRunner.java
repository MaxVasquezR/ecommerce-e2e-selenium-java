package com.idat.qa.runners;

import io.cucumber.picocontainer.PicoFactory;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Configuración común de Cucumber. Cada subclase ejecuta TODOS los escenarios en un navegador.
 * <p>
 * Maven (failsafe) lanza cada runner en su propio proceso, así que Chrome y Edge corren en paralelo sin
 * compartir estado. La propiedad "context" es la que usa Serenity para distinguir los resultados de cada
 * navegador en el reporte.
 * <p>
 * Cucumber marca su runner de TestNG como obsoleto (recomienda el motor de JUnit Platform), pero sigue siendo
 * compatible con la versión de Cucumber que usa Serenity 5.4.2. Se mantiene porque el proyecto se ejecuta con TestNG.
 */
@SuppressWarnings("removal")
@CucumberOptions(
        features = "classpath:features",
        glue = "com.idat.qa.steps",
        // PicoContainer inyecta TestContext en las clases de steps (serenity-cucumber trae otra fábrica sin esa función)
        objectFactory = PicoFactory.class,
        plugin = {
                "net.serenitybdd.cucumber.core.plugin.SerenityReporterParallel",
                "com.idat.qa.listeners.ConsoleReporter"})
public abstract class CucumberRunner extends AbstractTestNGCucumberTests {

    protected static void useBrowser(String browser) {
        System.setProperty("browser", browser);
        System.setProperty("context", browser);
    }
}
