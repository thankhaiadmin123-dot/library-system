# Quản lý lỗi, chất lượng mã nguồn và Test Report (PI 3.3, 4.2)

## 1. Quản lý lỗi (GitHub Issues)
Dùng mẫu `.github/ISSUE_TEMPLATE/bug_report.yml`. Vòng đời: `New → Open → In Progress → Fixed → Verified → Closed` (hoặc `Rejected / Deferred`).
- Mỗi lỗi có: ID (số issue), mô tả, **mức độ** S1–S5, **ưu tiên** P1–P3, trạng thái, **commit sửa** (ghi `Fixes #id` trong commit), test case liên quan.
- Đồng bộ danh sách vào `docs/defects/defects.csv` (xuất từ `gh issue list --state all --json …`) để chạy `python3 tools/defect_density.py`.
- **Defect density = số lỗi của module / KLOC của module** (LOC đếm tự động trong `tools/defect_density.py`).

## 2. Quality Gate SonarQube
Chạy `docker compose -f docker-compose.sonar.yml up -d`, tạo token, rồi `SONAR_TOKEN=… ./sonar/setup-quality-gate.sh`.
| Điều kiện | Đạt | Chưa đạt |
|---|---|---|
| Coverage | ≥ 60% | < 60% |
| Bugs / Vulnerabilities | 0 | > 0 |
| Duplicated lines | ≤ 3% | > 3% |
| Reliability / Security / Maintainability rating | A | B trở xuống |
Phải ghi lại các chỉ số bugs, vulnerabilities, code smells, duplication, cognitive complexity, coverage từ trang Sonar (ảnh + xuất báo cáo) và xử lý/giải trình các cảnh báo.

## 3. Mẫu Test Report (điền bằng số liệu từ báo cáo thật)
| Chỉ số | Nguồn dữ liệu | Giá trị |
|---|---|---|
| Tổng test / pass / fail / skip | `backend/target/surefire-reports`, `failsafe-reports`, `ui-tests/results/junit.xml` | *điền* |
| Line coverage toàn backend; module ưu tiên | `backend/target/site/jacoco/index.html` | *điền* |
| Defect density theo module | `tools/defect_density.py` | *điền* |
| Hiệu năng 10/50/100/200 user | `performance/results/summary.md` (từ `.jtl`) | *điền* |
| Bảo mật (số phát hiện High/Med/Low trước & sau sửa) | `security/zap/out/*.json` | *điền* |
| Chất lượng mã | SonarQube dashboard | *điền* |
| Xu hướng theo tuần | `docs/reports/weekly-metrics.csv` → `python3 tools/weekly_trend.py` | *điền* |
| Đánh giá sẵn sàng phát hành | So với tiêu chí ở Test Plan §7 | **Sẵn sàng / Sẵn sàng có điều kiện / Chưa sẵn sàng** |
Phải nêu rõ **giới hạn** (môi trường chạy, số lần lặp, phạm vi ngoài kiểm thử) và **khuyến nghị** trước khi phát hành.
