package com.amazon.ops.triage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/**
 * Detects known production issue patterns and classifies them.
 * Easy to extend with more patterns relevant to your services.
 */
public class IssueDetector {

    private static final Logger log = LoggerFactory.getLogger(IssueDetector.class);

    private final AlertService alertService;
    private final AtomicLong totalLinesProcessed = new AtomicLong(0);
    private final AtomicLong totalIssuesFound = new AtomicLong(0);

    // Pattern → (Category, Severity, Suggested Action)
    private final Map<Pattern, IssueDefinition> patterns = new LinkedHashMap<>();

    public IssueDetector(AlertService alertService) {
        this.alertService = alertService;
        registerDefaultPatterns();
    }

    private void registerDefaultPatterns() {
        // OutOfMemory
        patterns.put(
                Pattern.compile("OutOfMemoryError|java\\.lang\\.OutOfMemoryError", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("OutOfMemory", "CRITICAL",
                        "Increase heap size (-Xmx) or investigate memory leak. Consider running: scripts/restart_service.sh")
        );

        // NullPointer / common runtime exceptions
        patterns.put(
                Pattern.compile("NullPointerException|NPE", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("NullPointer", "HIGH",
                        "Check recent code changes. Add null checks. Review stack trace.")
        );

        // Connection / network issues
        patterns.put(
                Pattern.compile("Connection refused|Connection reset|ConnectException|SocketTimeoutException", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("ConnectionFailure", "HIGH",
                        "Check downstream service health, network, security groups / firewalls.")
        );

        // Database related
        patterns.put(
                Pattern.compile("SQLException|Deadlock|Lock wait timeout|Connection pool", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("DatabaseIssue", "HIGH",
                        "Check DB connections, slow queries, connection pool size.")
        );

        // Disk / IO
        patterns.put(
                Pattern.compile("No space left on device|DiskFull|IOException.*space", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("DiskSpace", "CRITICAL",
                        "Free up disk space. Run: scripts/check_disk.sh")
        );

        // Generic ERROR level (catch-all for ERROR lines)
        patterns.put(
                Pattern.compile("\\bERROR\\b|\\bFATAL\\b", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("GenericError", "MEDIUM",
                        "Review full stack trace and recent deployments.")
        );

        // High latency indicator (example)
        patterns.put(
                Pattern.compile("took \\d{4,}ms|latency.*[5-9]\\d{3,}ms|response.?time.*>.?5s", Pattern.CASE_INSENSITIVE),
                new IssueDefinition("HighLatency", "MEDIUM",
                        "Investigate slow endpoints, DB queries, or external calls.")
        );
    }

    public void processLine(String line) {
        totalLinesProcessed.incrementAndGet();

        for (Map.Entry<Pattern, IssueDefinition> entry : patterns.entrySet()) {
            if (entry.getKey().matcher(line).find()) {
                IssueDefinition def = entry.getValue();
                totalIssuesFound.incrementAndGet();

                log.warn("Issue detected [{}] severity={} → {}", def.category, def.severity, line.trim());

                alertService.createAlert(def.category, def.severity, line.trim(), def.suggestedAction);
                break; // only one alert per line
            }
        }
    }

    public long getTotalLinesProcessed() {
        return totalLinesProcessed.get();
    }

    public long getTotalIssuesFound() {
        return totalIssuesFound.get();
    }

    private static class IssueDefinition {
        final String category;
        final String severity;
        final String suggestedAction;

        IssueDefinition(String category, String severity, String suggestedAction) {
            this.category = category;
            this.severity = severity;
            this.suggestedAction = suggestedAction;
        }
    }
}
