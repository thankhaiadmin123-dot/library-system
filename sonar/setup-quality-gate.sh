#!/usr/bin/env bash
# Tạo Quality Gate "Library Gate" và gán cho dự án. Dùng: SONAR_URL=http://localhost:9000 SONAR_TOKEN=xxx ./sonar/setup-quality-gate.sh
set -euo pipefail
URL="${SONAR_URL:-http://localhost:9000}"; AUTH=(-u "${SONAR_TOKEN}:")
GATE="Library Gate"; PROJECT="${SONAR_PROJECT:-library-system}"
curl -fsS "${AUTH[@]}" -X POST "$URL/api/qualitygates/create" --data-urlencode "name=$GATE" || true
cond() { curl -fsS "${AUTH[@]}" -X POST "$URL/api/qualitygates/create_condition" \
  --data-urlencode "gateName=$GATE" --data-urlencode "metric=$1" --data-urlencode "op=$2" --data-urlencode "error=$3" > /dev/null; }
cond coverage LT 60                 # coverage < 60%  -> Failed
cond bugs GT 0                      # có bug           -> Failed
cond vulnerabilities GT 0           # có lỗ hổng        -> Failed
cond duplicated_lines_density GT 3  # trùng lặp > 3%    -> Failed
cond reliability_rating GT 1        # rating phải là A
cond security_rating GT 1
cond sqale_rating GT 1              # maintainability phải là A
curl -fsS "${AUTH[@]}" -X POST "$URL/api/qualitygates/select" \
  --data-urlencode "gateName=$GATE" --data-urlencode "projectKey=$PROJECT"
echo "Đã tạo và gán Quality Gate '$GATE' cho $PROJECT"
