package com.amazon.ops.triage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Very simple metrics reporter.
 * In a real system you would expose Prometheus / Micrometer metrics.
 */
public class MetricsEndpoint {

    private static final Logger log = LoggerFactory.getLogger(MetricsEndpoint.class);

    public static void printStatus(IssueDetector detector, AlertService alertService) {
        log.info("=== Metrics Snapshot ===");
        log.info("Lines processed : {}", detector.getTotalLinesProcessed());
        log.info("Issues detected : {}", detector.getTotalIssuesFound());
        log.info("Alerts created  : {}", alertService.getTotalAlerts());
        log.info("========================");
    }
}
