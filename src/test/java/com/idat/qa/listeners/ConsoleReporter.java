package com.idat.qa.listeners;

import com.idat.qa.config.ConfigReader;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.Result;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestCaseStarted;
import io.cucumber.plugin.event.TestRunFinished;
import io.cucumber.plugin.event.TestRunStarted;
import io.cucumber.plugin.event.TestStepFinished;
import io.cucumber.plugin.event.TestStepStarted;
import io.cucumber.plugin.event.WriteEvent;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Plugin de Cucumber que muestra en consola el avance de cada escenario con el navegador en el que se ejecuta.
 * Como Chrome y Edge corren a la vez, cada línea indica a qué navegador pertenece.
 */
public class ConsoleReporter implements ConcurrentEventListener {

    private final AtomicInteger passed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicInteger skipped = new AtomicInteger();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, event -> log("========== Inicio: " + browserName() + " =========="));
        publisher.registerHandlerFor(TestCaseStarted.class, this::onScenarioStarted);
        publisher.registerHandlerFor(TestStepStarted.class, this::onStepStarted);
        publisher.registerHandlerFor(TestStepFinished.class, this::onStepFinished);
        publisher.registerHandlerFor(WriteEvent.class, event -> log("      " + event.getText()));
        publisher.registerHandlerFor(TestCaseFinished.class, this::onScenarioFinished);
        publisher.registerHandlerFor(TestRunFinished.class, this::onRunFinished);
    }

    private void onScenarioStarted(TestCaseStarted event) {
        log("[RUN ] [" + browser() + "] " + event.getTestCase().getName());
    }

    private void onStepStarted(TestStepStarted event) {
        if (event.getTestStep() instanceof PickleStepTestStep step) {
            log("   -> " + step.getStep().getKeyword() + step.getStep().getText());
        }
    }

    /** Solo se informa el resultado de los pasos que no pasaron (fallidos, omitidos o sin definir). */
    private void onStepFinished(TestStepFinished event) {
        Status status = event.getResult().getStatus();
        if (event.getTestStep() instanceof PickleStepTestStep && status != Status.PASSED) {
            log("      <-- " + status);
        }
    }

    private void onScenarioFinished(TestCaseFinished event) {
        Result result = event.getResult();
        String name = "[" + browser() + "] " + event.getTestCase().getName() + " (" + result.getDuration().toMillis() / 1000.0 + " s)";
        switch (result.getStatus()) {
            case PASSED -> {
                passed.incrementAndGet();
                log("[PASS] " + name);
            }
            case SKIPPED -> {
                skipped.incrementAndGet();
                log("[SKIP] " + name);
            }
            default -> {
                failed.incrementAndGet();
                log("[FAIL] " + name);
                if (result.getError() != null) {
                    log("       Motivo: " + result.getError().getMessage());
                } else {
                    log("       Motivo: paso " + result.getStatus());
                }
            }
        }
    }

    private void onRunFinished(TestRunFinished event) {
        log("========== Fin: " + browserName() + " | OK: " + passed + " | Fallidas: " + failed
                + " | Omitidas: " + skipped + " ==========");
    }

    private static String browser() {
        return ConfigReader.get("browser").toUpperCase();
    }

    private static String browserName() {
        return switch (browser()) {
            case "CHROME" -> "Google Chrome";
            case "EDGE" -> "Microsoft Edge";
            default -> browser();
        };
    }

    private static void log(String message) {
        System.out.println(message);
    }
}
