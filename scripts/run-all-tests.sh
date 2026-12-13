#!/usr/bin/env bash
# MỘT LỆNH chạy toàn bộ kiểm thử tự động: unit + API + coverage (backend) rồi UI (cần stack đang chạy).
# Dùng: ./scripts/run-all-tests.sh        (UI test dùng http://localhost:3000, API http://localhost:8080)
set -euo pipefail
cd "$(dirname "$0")/.."
echo "== 1/3 Backend: unit + API test + JaCoCo =="
( cd backend && mvn -B verify )
echo "== 2/3 Khởi động stack (MySQL + backend + frontend) =="
docker compose up -d --build
for i in $(seq 1 60); do curl -fsS http://localhost:8080/actuator/health >/dev/null && break; sleep 3; done
echo "== 3/3 UI test (Playwright, Page Object Model) =="
( cd ui-tests && npm install --no-audit --no-fund && npx playwright install chromium \
  && UI_BASE_URL=http://localhost:3000 API_URL=http://localhost:8080 npx playwright test )
echo "Báo cáo: backend/target/site/jacoco/index.html | backend/target/surefire-reports | backend/target/failsafe-reports | ui-tests/playwright-report/index.html"
