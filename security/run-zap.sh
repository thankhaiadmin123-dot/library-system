#!/usr/bin/env bash
# CI Linux: only scan the isolated test stack on localhost.
set -euo pipefail
cd "$(dirname "$0")/.."

WEB="${1:-http://localhost:3000}"
API="${2:-http://localhost:8080}"
if [[ "$WEB" != "http://localhost:3000" || "$API" != "http://localhost:8080" ]]; then
  echo "This CI script only supports the local test stack." >&2
  exit 1
fi

OUT="$PWD/security/zap/out"
mkdir -p "$OUT"
chmod a+rwx "$OUT"
IMG="ghcr.io/zaproxy/zaproxy:stable"
COMMON=(run --rm --network host -v "$PWD/security/zap:/zap/wrk:rw")
FAILED=0
: > "$OUT/exit-codes.txt"

run_scan() {
  local name="$1"
  shift
  local code=0
  docker "${COMMON[@]}" "$@" 2>&1 | tee "$OUT/$name.log" || code=$?
  printf '%s=%s\n' "$name" "$code" >> "$OUT/exit-codes.txt"

  if [[ "$code" != 0 && "$code" != 2 ]]; then
    echo "$name failed (exit $code)." >&2
    return 1
  fi

  for ext in html json; do
    if [[ ! -s "$OUT/$name.$ext" ]]; then
      echo "Missing report: $name.$ext" >&2
      return 1
    fi
  done
  return 0
}

run_scan baseline "$IMG" zap-baseline.py \
  -t "$WEB" -c rules.tsv -r out/baseline.html \
  -J out/baseline.json -w out/baseline.md || FAILED=1

TOKEN=$(curl -fsS --max-time 20 -X POST "$API/api/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"username":"member1","password":"Member@123"}' \
  | python3 -c 'import sys,json; print(json.load(sys.stdin)["token"])')
test -n "$TOKEN"
if [[ "${GITHUB_ACTIONS:-}" == "true" ]]; then
  echo "::add-mask::$TOKEN"
fi
curl -fsS --max-time 20 "$API/api/books?size=1" \
  -H "Authorization: Bearer $TOKEN" >/dev/null

export ZAP_AUTH_HEADER="Authorization"
export ZAP_AUTH_HEADER_VALUE="Bearer $TOKEN"
export ZAP_AUTH_HEADER_SITE="localhost:8080"

run_scan api-auth \
  -e ZAP_AUTH_HEADER -e ZAP_AUTH_HEADER_VALUE -e ZAP_AUTH_HEADER_SITE \
  "$IMG" zap-api-scan.py \
  -t "$API/v3/api-docs" -f openapi \
  -r out/api-auth.html -J out/api-auth.json || FAILED=1
unset TOKEN ZAP_AUTH_HEADER ZAP_AUTH_HEADER_VALUE ZAP_AUTH_HEADER_SITE

# Summarize actual scanner results; fail on Medium/High alert types.
python3 - "$OUT" <<'PY' || FAILED=1
import csv
import json
import sys
from pathlib import Path

root = Path(sys.argv[1])
levels = {0: "Informational", 1: "Low", 2: "Medium", 3: "High"}
failed = False
with (root / "summary.csv").open("w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["Scan", "Risk", "AlertTypes"])
    for name in ("baseline", "api-auth"):
        try:
            report = json.loads((root / f"{name}.json").read_text(encoding="utf-8"))
            sites = report["site"]
            if not sites:
                raise ValueError("No sites in report")
            counts = {k: 0 for k in levels}
            for site in sites:
                for alert in site.get("alerts", []):
                    counts[int(alert["riskcode"])] += 1
            for risk, label in levels.items():
                w.writerow([name, label, counts[risk]])
                print(f"{name}: {label}={counts[risk]}")
            failed |= counts[2] > 0 or counts[3] > 0
        except (OSError, ValueError, KeyError, TypeError) as exc:
            print(f"{name}: invalid/missing report: {exc}", file=sys.stderr)
            failed = True
sys.exit(int(failed))
PY

exit "$FAILED"
