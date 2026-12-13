# Phương pháp tính mật độ lỗi

Nguồn: github-issues.json do người dùng xuất từ GitHub; Issue #3–#9.
Có 7 Issue (6 closed, 1 open); 85,71% là tỷ lệ đóng Issue, không phải tỷ lệ sửa lỗi chức năng. Các ngày tạo/đóng lấy từ GitHub và chuyển sang UTC+7. Issue lập hồi cứu, không đại diện thời điểm phát hiện/sửa lỗi.

- #3: 1 lỗi chức năng được xác nhận; gán module book theo nghiệp vụ tải ảnh bìa bị ảnh hưởng, dù handler sửa nằm trong mã dùng chung.
- #4–#6: 3 lỗi hạ tầng CI/CD, báo cáo riêng.
- #7: 1 Issue tổng hợp 8 phát hiện phân tích tĩnh; không coi là 8 lỗi chức năng, không tính vào mật độ lỗi nghiệp vụ.
- #8: rà soát cảnh báo CSRF; không xác nhận lỗ hổng.
- #9: 5 cảnh báo npm audit chưa đánh giá, Issue còn mở.

Commit 91bdba2 ở #3 và #7 là snapshot chứa bản sửa trước khi khởi tạo Git; không phải commit sửa riêng. Commit 281b8d7 là commit giải trình ngoại lệ bảo mật.

## Mật độ lỗi

Số lỗi chức năng đã ghi nhận (bao gồm lỗi đã đóng và đang mở) / (LOC/1000).
Giới hạn ở bốn module backend được ánh xạ tường minh trong tools/defect_density.py: auth (gồm security), book (gồm ảnh bìa), loan, user. Không tính DTO, config, exception dùng chung, application bootstrap, test, frontend hoặc CI/CD. LOC là ước lượng theo dòng mã vật lý không trống, bỏ các dòng bắt đầu bằng dấu chú thích, import và package; không phải số ncloc của SonarQube. Số liệu tổng chỉ đại diện phạm vi bốn module, không đại diện toàn backend. Giá trị 0 nghĩa là không có lỗi chức năng được ghi nhận trong dữ liệu Issue hiện có, không chứng minh module không có lỗi.

Tính LOC từ bản mã nguồn hiện tại ở máy người dùng bằng script, không lấy LOC từ snapshot cũ.
