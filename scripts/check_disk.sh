#!/usr/bin/env bash
# Simple disk space check + safe suggestions
# Usage: ./scripts/check_disk.sh

set -euo pipefail

echo "=== Disk Space Check $(date -u) ==="
echo

echo ">> Filesystem usage:"
df -h
echo

echo ">> Top 10 largest directories under /var/log (if accessible):"
if [ -d /var/log ]; then
  du -h /var/log 2>/dev/null | sort -hr | head -10 || echo "Permission denied or empty"
else
  echo "/var/log not found (running in container?)"
fi
echo

echo ">> /tmp usage:"
du -sh /tmp 2>/dev/null || echo "Cannot access /tmp"
echo

echo "Suggestions:"
echo "  - Rotate or compress old application logs"
echo "  - Clear old temporary files"
echo "  - Increase disk size if this is a persistent issue"
echo "=== Done ==="
