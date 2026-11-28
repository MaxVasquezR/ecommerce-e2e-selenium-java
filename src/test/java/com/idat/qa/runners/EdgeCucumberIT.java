package com.idat.qa.runners;

/** Ejecuta todos los escenarios en Microsoft Edge. */
public class EdgeCucumberIT extends CucumberRunner {

    static {
        useBrowser("edge");
    }
}
