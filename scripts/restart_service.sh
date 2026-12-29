#!/usr/bin/env bash
# Safe service restart helper (example)
# In real environments replace with systemctl / supervisor / your process manager

set -euo pipefail

SERVICE_NAME="${1:-myapp}"

echo "=== Restart helper for service: $SERVICE_NAME ==="
echo "Time: $(date -u)"

# Example only – replace with your real commands
echo "[*] This is a template script."
echo "[*] In production you would typically do:"
echo "    sudo systemctl stop $SERVICE_NAME"
echo "    # optional health / drain checks"
echo "    sudo systemctl start $SERVICE_NAME"
echo "    sudo systemctl status $SERVICE_NAME"

echo
echo "For Docker based apps you might do:"
echo "    docker restart $SERVICE_NAME"
echo
echo "=== Script finished (no real restart performed) ==="
