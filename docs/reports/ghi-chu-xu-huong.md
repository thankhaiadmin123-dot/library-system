# Ghi chú về phương pháp và nguồn minh chứng

- W50 (13/12/2026, giờ Việt Nam): dữ liệu tổng hợp từ các lần chạy local trong cùng ngày, không phải cùng một workflow. Nguồn historical-test-reports.zip: Surefire 61 pass; Failsafe 90 pass; UI log sau sửa 19 pass; JaCoCo 316/338 dòng, 102/158 nhánh. Không có số liệu lỗi chức năng đang mở ở thời điểm này nên bỏ trống.
- W51 (14/12/2026, giờ Việt Nam): backend-reports.zip, ui-and-zap-reports.zip, sonar-ci-reports.zip; 61 unit + 92 API + 19 UI = 172 pass, không fail/skip; JaCoCo 337/360 dòng, 102/158 nhánh. Sonar log xác nhận commit 2c56e5f. github-issues.json xác nhận 1 Issue mở là cảnh báo phụ thuộc chưa đánh giá; 0 lỗi chức năng đã xác nhận đang mở trong danh sách hiện có.
- UI local lần đầu 19 fail vì thiếu Chromium executable (ui-test-log.txt). Lần local sau sửa 19 pass (ui-test-after-sonar-fix.txt); CI cuối 19 pass. Không gộp lần thất bại do môi trường vào số liệu snapshot chạy lại; không coi là 19 lỗi chức năng.
- Các mốc chỉ cách nhau khoảng một ngày, thuộc hai tuần ISO khác nhau theo UTC+7. Không có dữ liệu theo dõi 10 tuần; biểu đồ theo tuần chỉ mô tả hai mốc quan sát, không chứng minh xu hướng dài hạn.
- Tỷ lệ pass = pass/(pass+fail), không có skipped trong các snapshot này. Line Coverage dùng JaCoCo, không trộn với chỉ số Coverage của SonarQube.

- W51 cập nhật cuối: artifact PR #13, revision Sonar 64a9770, 61 unit + 97 API + 19 UI = 177 PASS, 0 fail/skip; JaCoCo không đổi (337/360 dòng, 102/158 nhánh). Hai lượt CI W51 được lưu riêng trong test-milestones.csv; weekly-metrics.csv lấy mốc cuối, không cộng dồn. Số lỗi chức năng đang mở 0 dựa trên danh sách lỗi đã ghi nhận trước đó, chưa có bản xuất Issues mới.
