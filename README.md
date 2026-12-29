# Production Issue Triage & Monitoring Tool

A lightweight System Development / Ops tool that automatically watches application logs, detects common production issues, creates structured alerts/tickets, and offers simple auto-remediation scripts.

**Built for System Development Engineer roles** – demonstrates:
- Production troubleshooting & diagnosis
- Building operational tools & automations
- Java + Python + Shell
- Linux operations
- Monitoring & alerting
- Deployment readiness
- Optional AWS integration points (EC2, S3, Lambda)

---

## Features

- **Log Watcher** (Java): Continuously tails log files and detects patterns (ERROR, Exception, high latency, OutOfMemory, connection failures)
- **Issue Classifier**: Categorizes issues and assigns severity
- **Alert Generator**: Creates structured JSON alerts + human-readable summary
- **Remediation Scripts** (Python + Bash): Common fixes (restart service, clear cache, rotate logs, free disk space)
- **Simple Dashboard metrics** (Prometheus-friendly endpoint)
- **CI/CD ready** GitHub Actions workflow
- **Docker support** for easy local & server deployment

---

## Project Structure

```
prod-issue-triage-tool/
├── src/main/java/com/amazon/ops/triage/
│   ├── TriageApplication.java          # Main entry
│   ├── LogWatcher.java                 # Core log monitoring
│   ├── IssueDetector.java              # Pattern matching & classification
│   ├── AlertService.java               # Alert creation
│   └── MetricsEndpoint.java            # Simple metrics
├── src/main/resources/
│   └── application.properties
├── scripts/
│   ├── remediate.py                    # Python remediation helper
│   ├── check_disk.sh                   # Disk space check & cleanup
│   ├── restart_service.sh              # Safe service restart
│   └── tail_and_alert.sh               # Simple bash alternative
├── monitoring/
│   └── prometheus.yml                  # Example scrape config
├── .github/workflows/
│   └── ci.yml                          # Build & test pipeline
├── Dockerfile
├── docker-compose.yml
├── pom.xml                             # Maven build
└── README.md
```

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Python 3.8+
- Docker (optional but recommended)

### Build & Run locally

```bash
# Build
mvn clean package -DskipTests

# Run the Java watcher (watches logs/app.log by default)
java -jar target/prod-issue-triage-tool-1.0.0.jar

# Or with custom log path
java -jar target/prod-issue-triage-tool-1.0.0.jar --log.path=/var/log/myapp/app.log
```

### Using Docker

```bash
docker-compose up --build
```

### Generate sample log for testing

```bash
# In another terminal
./scripts/generate_sample_logs.sh
```

---

## How it works

1. `LogWatcher` tails the configured log file
2. `IssueDetector` matches lines against known patterns
3. When an issue is found → `AlertService` creates a structured alert
4. Alerts are written to `alerts/` directory (JSON + summary)
5. Optional: call remediation scripts based on issue type

---

## Example Alert Output

```json
{
  "id": "ISSUE-20251229-143022-001",
  "timestamp": "2025-12-29T14:30:22Z",
  "severity": "HIGH",
  "category": "OutOfMemory",
  "message": "java.lang.OutOfMemoryError: Java heap space",
  "logLine": "...",
  "suggestedAction": "Increase heap size or investigate memory leak. Run: scripts/restart_service.sh",
  "status": "OPEN"
}
```

---

## Deployment Notes (for interviews / real use)

- Can be deployed on any Linux EC2 / on-prem server
- Point it at real application logs
- Extend `IssueDetector` with more patterns specific to your services
- Hook alerts into Slack / PagerDuty / Amazon SNS / internal ticket system
- Add CloudWatch Logs integration or S3 log archival
- Use Lambda for serverless alerting if preferred

---

## Future Improvements (good talking points)

- Machine learning / generative AI for smarter root-cause suggestions
- Integration with Amazon EventBridge / SNS
- Auto-ticket creation in Jira / ServiceNow
- Health checks & self-healing for the tool itself
- Multi-service support with different log formats

---

## Author Notes

This is a clean starter project designed to showcase System Development Engineer skills:
operational excellence, automation, production support, and coding in Java + scripting languages.

Feel free to extend it heavily before pushing to your GitHub.
