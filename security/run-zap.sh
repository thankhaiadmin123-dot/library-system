#!/usr/bin/env bash
# Quét OWASP ZAP: (1) baseline vào giao diện web, (2) quét API CÓ XÁC THỰC bằng OpenAPI + JWT.
# Dùng: ./security/run-zap.sh [WEB_URL] [API_URL]   (hệ thống phải đang chạy: docker compose up -d --build)
# Trên Linux dùng --network host; trên Docker Desktop (Mac/Windows) đặt ZAP_NET="" và dùng host.docker.internal.
set -uo pipefail
cd "$(dirname "$0")/.."
WEB="${1:-http://localhost:3000}"; API="${2:-http://localhost:8080}"
OUT="$PWD/security/zap/out"; mkdir -p "$OUT"; chmod 777 "$OUT"
IMG="ghcr.io/zaproxy/zaproxy:stable"; NET="${ZAP_NET:---network host}"

TOKEN=$(curl -fsS -X POST "$API/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"member1","password":"Member@123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')

echo "== 1) ZAP baseline: $WEB =="
docker run --rm $NET -v "$PWD/security/zap:/zap/wrk:rw" -t "$IMG" zap-baseline.py \
  -t "$WEB" -c rules.tsv -r out/baseline.html -J out/baseline.json -w out/baseline.md -I 2>&1 | tee "$OUT/baseline.log"

echo "== 2) ZAP API scan có xác thực: $API/v3/api-docs =="
docker run --rm $NET -v "$PWD/security/zap:/zap/wrk:rw" -t "$IMG" zap-api-scan.py \
  -t "$API/v3/api-docs" -f openapi -r out/api-auth.html -J out/api-auth.json -I \
  -z "-config replacer.full_list(0).description=auth -config replacer.full_list(0).enabled=true \
-config replacer.full_list(0).matchtype=REQ_HEADER -config replacer.full_list(0).matchstr=Authorization \
-config replacer.full_list(0).regex=false -config replacer.full_list(0).replacement=\"Bearer $TOKEN\"" \
  2>&1 | tee "$OUT/api-auth.log"
echo "Báo cáo: security/zap/out/*.html|json|log"
