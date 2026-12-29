package com.amazon.ops.triage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Creates structured alerts (JSON + human readable summary)
 * and writes them to the alerts directory.
 */
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

    private final String alertsDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final AtomicLong alertCounter = new AtomicLong(0);
    private final AtomicLong totalAlerts = new AtomicLong(0);

    public AlertService(String alertsDir) {
        this.alertsDir = alertsDir;
    }

    public void createAlert(String category, String severity, String logLine, String suggestedAction) {
        long seq = alertCounter.incrementAndGet();
        totalAlerts.incrementAndGet();

        String timestamp = Instant.now().toString();
        String id = "ISSUE-" + FORMATTER.format(Instant.now()) + "-" + String.format("%03d", seq);

        Alert alert = new Alert(id, timestamp, severity, category, logLine, suggestedAction, "OPEN");

        // Write JSON
        Path jsonFile = Paths.get(alertsDir, id + ".json");
        try {
            Files.writeString(jsonFile, gson.toJson(alert));
            log.info("Alert written: {}", jsonFile);
        } catch (IOException e) {
            log.error("Failed to write alert JSON", e);
        }

        // Also write a simple human-readable summary
        Path summaryFile = Paths.get(alertsDir, id + ".txt");
        String summary = String.format(
                "=== PRODUCTION ISSUE ALERT ===%n" +
                "ID       : %s%n" +
                "Time     : %s%n" +
                "Severity : %s%n" +
                "Category : %s%n" +
                "Message  : %s%n" +
                "Action   : %s%n" +
                "Status   : OPEN%n" +
                "===============================%n",
                id, timestamp, severity, category, logLine, suggestedAction
        );

        try {
            Files.writeString(summaryFile, summary);
        } catch (IOException e) {
            log.error("Failed to write alert summary", e);
        }
    }

    public long getTotalAlerts() {
        return totalAlerts.get();
    }

    // Simple POJO for JSON
    public static class Alert {
        public final String id;
        public final String timestamp;
        public final String severity;
        public final String category;
        public final String message;
        public final String suggestedAction;
        public final String status;

        public Alert(String id, String timestamp, String severity, String category,
                     String message, String suggestedAction, String status) {
            this.id = id;
            this.timestamp = timestamp;
            this.severity = severity;
            this.category = category;
            this.message = message;
            this.suggestedAction = suggestedAction;
            this.status = status;
        }
    }
}
