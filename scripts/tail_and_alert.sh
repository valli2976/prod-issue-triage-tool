#!/usr/bin/env bash
# Lightweight pure-bash alternative for quick demos
# Usage: ./scripts/tail_and_alert.sh /path/to/app.log

LOG_FILE="${1:-logs/app.log}"
ALERTS_DIR="alerts"
mkdir -p "$ALERTS_DIR" "$(dirname "$LOG_FILE")"

echo "Tailing $LOG_FILE (bash version)..."
echo "Alerts will go to $ALERTS_DIR/"

tail -F "$LOG_FILE" | while read -r line; do
  if echo "$line" | grep -qiE "OutOfMemoryError|NullPointerException|Connection refused|No space left|ERROR|FATAL"; then
    TS=$(date -u +"%Y%m%d-%H%M%S")
    ID="BASH-ISSUE-$TS-$$"
    echo "ALERT: $line"
    cat > "$ALERTS_DIR/${ID}.txt" <<EOF
=== BASH ALERT ===
ID: $ID
Time: $(date -u)
Line: $line
==================
EOF
  fi
done
