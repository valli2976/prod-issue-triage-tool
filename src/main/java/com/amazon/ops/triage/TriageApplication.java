package com.amazon.ops.triage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Main entry point for the Production Issue Triage Tool.
 * Starts the log watcher and optional metrics reporter.
 */
public class TriageApplication {

    private static final Logger log = LoggerFactory.getLogger(TriageApplication.class);

    public static void main(String[] args) {
        log.info("=== Production Issue Triage Tool starting ===");

        String logPath = System.getProperty("log.path", "logs/app.log");
        String alertsDir = System.getProperty("alerts.dir", "alerts");
        long pollInterval = Long.parseLong(System.getProperty("poll.interval.ms", "2000"));

        // Override from command line style args if provided
        for (int i = 0; i < args.length; i++) {
            if ("--log.path".equals(args[i]) && i + 1 < args.length) {
                logPath = args[i + 1];
            }
            if ("--alerts.dir".equals(args[i]) && i + 1 < args.length) {
                alertsDir = args[i + 1];
            }
        }

        // Ensure directories exist
        try {
            Files.createDirectories(Paths.get(alertsDir));
            Path logFile = Paths.get(logPath);
            if (!Files.exists(logFile.getParent())) {
                Files.createDirectories(logFile.getParent());
            }
            if (!Files.exists(logFile)) {
                Files.createFile(logFile);
                log.info("Created empty log file at: {}", logPath);
            }
        } catch (IOException e) {
            log.error("Failed to prepare directories", e);
            System.exit(1);
        }

        AlertService alertService = new AlertService(alertsDir);
        IssueDetector detector = new IssueDetector(alertService);
        LogWatcher watcher = new LogWatcher(logPath, detector, pollInterval);

        // Start watcher in background
        Thread watcherThread = new Thread(watcher, "log-watcher");
        watcherThread.setDaemon(false);
        watcherThread.start();

        // Optional metrics printer
        ScheduledExecutorService metrics = Executors.newSingleThreadScheduledExecutor();
        metrics.scheduleAtFixedRate(() -> {
            MetricsEndpoint.printStatus(detector, alertService);
        }, 10, 30, TimeUnit.SECONDS);

        log.info("Watching log file: {}", logPath);
        log.info("Alerts will be written to: {}", alertsDir);
        log.info("Press Ctrl+C to stop");

        // Keep main thread alive
        try {
            watcherThread.join();
        } catch (InterruptedException e) {
            log.info("Shutting down...");
            watcher.stop();
            metrics.shutdownNow();
        }
    }
}
