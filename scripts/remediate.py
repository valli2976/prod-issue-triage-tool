#!/usr/bin/env python3
"""
Simple remediation helper script.
Called manually or can be extended to be triggered by the Java tool.

Usage:
    python3 scripts/remediate.py --issue DiskSpace
    python3 scripts/remediate.py --issue OutOfMemory --service myapp
"""

import argparse
import subprocess
import sys
from datetime import datetime


def run_cmd(cmd: list[str]) -> tuple[int, str]:
    try:
        result = subprocess.run(cmd, capture_output=True, text=True, timeout=60)
        return result.returncode, result.stdout + result.stderr
    except Exception as e:
        return 1, str(e)


def handle_disk_space():
    print("[*] Checking disk usage...")
    code, out = run_cmd(["df", "-h"])
    print(out)

    print("[*] Looking for large log files / temp files...")
    code, out = run_cmd(["du", "-sh", "/var/log/*", "/tmp/*"], )
    # Note: in real env you would add safe cleanup logic here
    print("Suggestion: review and clean old logs under /var/log and /tmp")
    print("You can also run: scripts/check_disk.sh")


def handle_oom(service: str):
    print(f"[*] OutOfMemory suggested actions for service: {service}")
    print("1. Check current heap settings")
    print("2. Collect heap dump if possible")
    print("3. Restart service safely:")
    print(f"   ./scripts/restart_service.sh {service}")


def handle_connection():
    print("[*] Connection failure checklist:")
    print("- Check if downstream service is up")
    print("- Verify security groups / firewall rules")
    print("- Test network connectivity (telnet / curl / nc)")
    print("- Review recent deployments of dependent services")


def main():
    parser = argparse.ArgumentParser(description="Production Issue Remediation Helper")
    parser.add_argument("--issue", required=True,
                        choices=["DiskSpace", "OutOfMemory", "ConnectionFailure", "Generic"],
                        help="Type of issue to remediate")
    parser.add_argument("--service", default="myapp", help="Service name (for restart etc.)")
    args = parser.parse_args()

    print(f"=== Remediation started at {datetime.utcnow().isoformat()}Z ===")
    print(f"Issue type : {args.issue}")

    if args.issue == "DiskSpace":
        handle_disk_space()
    elif args.issue == "OutOfMemory":
        handle_oom(args.service)
    elif args.issue == "ConnectionFailure":
        handle_connection()
    else:
        print("No automated remediation available. Please investigate manually.")

    print("=== Remediation finished ===")


if __name__ == "__main__":
    main()
