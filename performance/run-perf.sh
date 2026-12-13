#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/.."

HOST="${1:-localhost}"
PORT="${2:-8080}"

shift $(( $# >= 2 ? 2 : $# ))

LEVELS=("$@")

[ ${#LEVELS[@]} -eq 0 ] && LEVELS=(10 50 100 200)

RAMP="${RAMP:-60}"
ITER="${ITER:-30}"

mkdir -p performance/results

RUN="$(mktemp -d "performance/results/run_$(date +%Y%m%d_%H%M%S)_XXXXXX")"

for N in "${LEVELS[@]}"; do

  OUT="$RUN/load_${N}"

  mkdir -p "$OUT"

  echo "=== ${N} users, ramp-up ${RAMP}s ==="

  jmeter -n -t performance/library-load-test.jmx \
    -Jhost="$HOST" \
    -Jport="$PORT" \
    -Jusers="$N" \
    -Jrampup="$RAMP" \
    -Jiterations="$ITER" \
    -Jthink=1000 \
    -Jcsv="$PWD/performance/users.csv" \
    -Jjmeter.save.saveservice.thread_counts=true \
    -l "$OUT/result.jtl" \
    -j "$OUT/jmeter.log" \
    -e -o "$OUT/report"

  python3 tools/summarize_jtl.py \
    "$OUT/result.jtl" \
    --users "$N" >> "$RUN/summary.md"

done

echo "Results: $RUN"