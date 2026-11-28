package com.idat.qa.runners;

/** Ejecuta todos los escenarios en Google Chrome. */
public class ChromeCucumberIT extends CucumberRunner {

    static {
        useBrowser("chrome");
    }
}
