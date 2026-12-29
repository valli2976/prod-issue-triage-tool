package com.valli.ops.triage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class IssueDetectorTest {
    @TempDir Path tempDir;
    @Test void detectsCriticalOutOfMemory() throws Exception {
        AlertService alerts = new AlertService(tempDir.toString());
        IssueDetector detector = new IssueDetector(alerts);
        detector.processLine("2026-12-29 ERROR java.lang.OutOfMemoryError: heap space");
        assertEquals(1, detector.getTotalLinesProcessed());
        assertEquals(1, detector.getTotalIssuesFound());
        assertEquals(1, alerts.getTotalAlerts());
        assertTrue(Files.list(tempDir).anyMatch(p -> p.toString().endsWith(".json")));
    }
    @Test void detectsConnectionAndDatabaseFailures() {
        AlertService alerts = new AlertService(tempDir.toString());
        IssueDetector detector = new IssueDetector(alerts);
        detector.processLine("WARN Downstream Connection refused");
        detector.processLine("ERROR Lock wait timeout exceeded");
        assertEquals(2, detector.getTotalIssuesFound());
    }
    @Test void ignoresHealthyInfoLines() throws Exception {
        AlertService alerts = new AlertService(tempDir.toString());
        IssueDetector detector = new IssueDetector(alerts);
        detector.processLine("INFO Health check passed in 12ms");
        assertEquals(0, detector.getTotalIssuesFound());
        assertEquals(0, Files.list(tempDir).count());
    }
}
