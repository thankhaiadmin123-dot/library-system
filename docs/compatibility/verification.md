# Biên bản ghi nhận kiểm thử tương thích

Ngày ghi nhận: 14/12/2026. Mốc mã nguồn: `64a9770`, PR #13.

| Test case | Kích thước/môi trường | Kết quả | Bằng chứng |
|---|---|---|---|
| TC-COMP-002 | Chrome DevTools, 360×800 | PASS | 4 ảnh tại responsive/; sinh viên xác nhận bảng danh sách mượn cuộn ngang được |
| TC-COMP-002 | 768×1024 | PASS theo xác nhận kiểm tra thủ công | Sinh viên báo không lỗi; không lưu ảnh riêng |
| TC-COMP-002 | 1920×1080 | PASS theo xác nhận kiểm tra thủ công | Sinh viên báo không lỗi; không lưu ảnh riêng |
| TC-COMP-001 | Chromium CI, Edge local | Minh chứng một phần | Playwright JUnit CI và log lần chạy Edge local trước đó |
| TC-COMP-001 | Đối chiếu Chrome/Firefox/Edge cùng kịch bản | Chưa xác minh | Chưa có xác nhận kết quả đầy đủ và phiên bản cả 3 trình duyệt |

Ảnh mobile: [Login](responsive/mobile-360-login.png), [Books](responsive/mobile-360-books.png), [Loans](responsive/mobile-360-loans.png), [Admin](responsive/mobile-360-admin.png).

Kết luận TC-COMP-002: PASS theo báo cáo thực hiện của sinh viên. Kiểm tra bằng viewport mô phỏng, không đồng nghĩa kiểm thử trên thiết bị vật lý. Chưa có minh chứng riêng về tất cả thao tác trên mọi viewport hoặc nội dung 2 thông báo lỗi DevTools từng xuất hiện; không suy luận chúng là lỗi ứng dụng hay đã khắc phục. TC-COMP-001 giữ Chưa xác minh. Không tạo ảnh hay log giả.
