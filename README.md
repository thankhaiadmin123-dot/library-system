# Hệ thống quản lý thư viện trực tuyến + bộ kiểm thử tự động

Đồ án: *Xây dựng hệ thống kiểm thử tự động và đánh giá chất lượng phần mềm cho hệ thống quản lý thư viện trực tuyến* — Thân Duy Khải, DTC235200391, CNTT K22G (GVHD: TS. Vũ Huy Lượng).
Toàn bộ backend, frontend và kiểm thử trong repo này do sinh viên tự xây dựng (bản tối thiểu theo đề cương).

## Cấu trúc
| Thư mục | Nội dung |
|---|---|
| `backend/` | Spring Boot 3.2 / Java 17 / MySQL; **unit test** (`*Test`), **API test** (`*IT`), JaCoCo |
| `frontend/` | React 18 + Vite (có `data-testid` cho UI test) |
| `ui-tests/` | Playwright, Page Object Model (12 test) |
| `performance/` | JMeter plan 3 luồng (tìm → mượn → trả), script 10/50/100/200 user |
| `security/` | Script OWASP ZAP (baseline + API scan có xác thực JWT) |
| `sonar/`, `docker-compose.sonar.yml` | SonarQube + Quality Gate |
| `docs/` | Phân tích yêu cầu, rủi ro, Test Plan, Scenario, 82 test case + RTM, quản lý lỗi, khung báo cáo |
| `tools/` | Sinh test case/RTM, tóm tắt `.jtl`, defect density, biểu đồ xu hướng |
| `.github/workflows/` | `ci.yml` (push/PR), `nightly-performance.yml` |

## Chạy hệ thống
```bash
docker compose up -d --build      # MySQL + backend (:8080) + frontend (:3000)
```
Mở http://localhost:3000 — tài khoản: `admin/Admin@123`, `librarian/Lib@12345`, `member1/Member@123`. Swagger: http://localhost:8080/swagger-ui.html.
Chạy dev: `cd backend && mvn spring-boot:run` (cần MySQL, xem `application.yml`) và `cd frontend && npm install && npm run dev` (:5173).

## Chạy kiểm thử
```bash
./scripts/run-all-tests.sh                 # MỘT LỆNH: unit + API + coverage + UI
cd backend && mvn -B verify                # chỉ backend (unit + API + JaCoCo, fail nếu < 60% / 70%)
```
Báo cáo: `backend/target/surefire-reports`, `failsafe-reports`, `backend/target/site/jacoco/index.html`, `ui-tests/playwright-report/index.html`, `ui-tests/results/junit.xml`.

## Hiệu năng, bảo mật, chất lượng mã
```bash
SEED_PERF=true docker compose up -d --build && ./performance/run-perf.sh localhost 8080 10 50 100 200   # cần JMeter 5.6+
./security/run-zap.sh http://localhost:3000 http://localhost:8080                                         # cần Docker
docker compose -f docker-compose.sonar.yml up -d && cd backend && mvn verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<TOKEN>
```
## CI/CD
Push/PR → `ci.yml`: build + unit + API + JaCoCo + Sonar (nếu có secret `SONAR_TOKEN`, `SONAR_HOST_URL`) → UI test + ZAP; artifact lưu 30 ngày. Nightly: JMeter. Bật branch protection: `./scripts/setup-branch-protection.sh <owner>/<repo>`.

## Lưu ý trung thực
Repo chứa **mã, cấu hình và mẫu tài liệu**; **không chứa số liệu kết quả**. Mọi con số trong báo cáo phải lấy từ lần chạy thật của bạn (đề cương yêu cầu kèm báo cáo công cụ và link pipeline).
