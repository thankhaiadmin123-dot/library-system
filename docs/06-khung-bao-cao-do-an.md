# Khung quyển báo cáo (3 chương theo đề cương) và minh chứng cần có

**Chương 1. Cơ sở lý thuyết:** kiểm thử phần mềm và các mức kiểm thử; kỹ thuật thiết kế test (EP, BVA, bảng quyết định); kiểm thử dựa trên rủi ro; unit/mock (JUnit, Mockito); API test; Page Object Model; độ bao phủ (JaCoCo); hiệu năng (JMeter, p95/p99, throughput); OWASP Top 10 và ZAP; SonarQube; CI/CD với GitHub Actions; defect density.

**Chương 2. Lập kế hoạch và thiết kế tài liệu kiểm thử:** phân tích hệ thống (`01`), phạm vi–rủi ro–chiến lược (`02`), Test Plan (`03`), Scenario (`04`), Test Case + RTM (`test-cases/`), thiết kế bộ kiểm thử tự động (cấu trúc dự án, POM, dữ liệu độc lập).

**Chương 3. Thực hiện và báo cáo kết quả:** kết quả unit/API/UI, coverage + phân tích nhánh chưa phủ, hiệu năng 4 mức tải + điểm nghẽn, bảo mật ZAP trước/sau sửa, SonarQube + quality gate, danh sách lỗi + defect density, pipeline (link run, artifact), Test Report và mức sẵn sàng phát hành.

| PI | Minh chứng phải nộp (chạy thật) |
|---|---|
| 1.1–1.3 | `01`, `02`, link repo + commit |
| 2.1–2.2 | `03`, `04`, `test-cases/test-cases.xlsx|csv`, `rtm.csv`, `coverage.md` |
| 2.3 | `mvn verify` + Playwright: JUnit XML / HTML report |
| 2.4 | `backend/target/site/jacoco/` (HTML + XML) + phân tích nhánh chưa phủ |
| 3.1 | `performance/results/load_*/result.jtl`, `report/`, `summary.md` |
| 3.2 | `security/zap/out/` (HTML, JSON, log) trước và sau sửa |
| 3.3 | Ảnh/báo cáo SonarQube, `defects.csv`, defect density |
| 4.1 | Link GitHub Actions run, log, artifact; ảnh branch protection |
| 4.2 | Test Report + biểu đồ xu hướng |
