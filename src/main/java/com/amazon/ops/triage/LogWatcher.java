package com.amazon.ops.triage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Continuously tails a log file and feeds new lines to the IssueDetector.
 * Designed for production log monitoring on Linux servers.
 */
public class LogWatcher implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(LogWatcher.class);

    private final String logPath;
    private final IssueDetector detector;
    private final long pollIntervalMs;
    private volatile boolean running = true;

    public LogWatcher(String logPath, IssueDetector detector, long pollIntervalMs) {
        this.logPath = logPath;
        this.detector = detector;
        this.pollIntervalMs = pollIntervalMs;
    }

    @Override
    public void run() {
        Path path = Paths.get(logPath);
        long lastKnownPosition = 0;

        // Start from end of file so we only see new lines
        try {
            if (Files.exists(path)) {
                lastKnownPosition = Files.size(path);
            }
        } catch (IOException e) {
            log.warn("Could not determine initial file size", e);
        }

        log.info("LogWatcher started on {}", logPath);

        while (running) {
            try {
                if (!Files.exists(path)) {
                    Thread.sleep(pollIntervalMs);
                    continue;
                }

                long currentSize = Files.size(path);

                // Handle log rotation (file got smaller)
                if (currentSize < lastKnownPosition) {
                    log.info("Log rotation detected, resetting position");
                    lastKnownPosition = 0;
                }

                if (currentSize > lastKnownPosition) {
                    try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "r")) {
                        raf.seek(lastKnownPosition);
                        String line;
                        while ((line = raf.readLine()) != null) {
                            detector.processLine(line);
                        }
                        lastKnownPosition = raf.getFilePointer();
                    }
                }

                Thread.sleep(pollIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("Error while watching log file", e);
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        log.info("LogWatcher stopped");
    }

    public void stop() {
        running = false;
    }
}
