#!/usr/bin/env bash
# Generates sample log lines so you can test the watcher immediately

set -euo pipefail

LOG_FILE="${1:-logs/app.log}"
mkdir -p "$(dirname "$LOG_FILE")"

echo "Generating sample logs into $LOG_FILE ..."
echo "Press Ctrl+C to stop"

while true; do
  TS=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
  RAND=$((RANDOM % 10))

  case $RAND in
    0)
      echo "$TS ERROR [http-nio-8080] java.lang.OutOfMemoryError: Java heap space" >> "$LOG_FILE"
      ;;
    1)
      echo "$TS ERROR [worker-3] java.lang.NullPointerException at com.example.Service.process(Service.java:42)" >> "$LOG_FILE"
      ;;
    2)
      echo "$TS ERROR [db-pool] java.sql.SQLException: Connection refused" >> "$LOG_FILE"
      ;;
    3)
      echo "$TS WARN  [scheduler] High latency detected - request took 5230ms" >> "$LOG_FILE"
      ;;
    4)
      echo "$TS ERROR [fs] java.io.IOException: No space left on device" >> "$LOG_FILE"
      ;;
    *)
      echo "$TS INFO  [main] Request processed successfully in $((RANDOM % 200))ms" >> "$LOG_FILE"
      ;;
  esac

  sleep 1
done
