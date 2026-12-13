# Thống kê thiết kế và thực thi test case

Mốc đối chiếu: 14/12/2026; CI có minh chứng tại commit `2c56e5f`; hiệu năng từ Nightly performance #1 (manual).

## Độ bao phủ thiết kế

- Tổng test case thiết kế: **82** (yêu cầu tối thiểu 60).
- FR có ít nhất một test case thiết kế: **11/11 (100%)** (yêu cầu ≥ 80%), không đồng nghĩa hoàn thành kiểm thử mọi tiêu chí.
- 4/4 NFR có test case thiết kế.
- 75 test case liên kết trực tiếp với JUnit/Playwright; 4 test case JMeter/ZAP; 3 test case có yêu cầu kiểm thử thủ công.
- Phân loại: Dương 25, Âm 32, Biên 11, Bất thường 6, Hiệu năng 2, Bảo mật 3, Khả dụng 1, Tương thích 2.

## Trạng thái thực thi 82 test case thiết kế

| Trạng thái | Số lượng |
|---|---:|
| PASS | 75 |
| FAIL | 0 |
| Chưa xác minh | 5 |
| Chưa chạy | 2 |
| Tổng | 82 |

Tỷ lệ test case thiết kế có minh chứng PASS đầy đủ: **75/82 = 91.46%**. Không tính các trường hợp thiếu minh chứng vào PASS. Chưa xác minh = đã có minh chứng một phần nhưng chưa đủ tiêu chí; Chưa chạy = chưa có minh chứng hoàn chỉnh cho kịch bản thiết kế (không khẳng định chưa từng thử một phần).

## Kết quả thực thi tự động riêng biệt

JUnit/Playwright: 61 unit + 92 API + 19 UI = **172/172 PASS**, 0 fail/skip. Đây là số phương thức/lượt test thực thi, không phải số test case thiết kế. Không cộng 172 vào 82 hoặc cộng mẫu JMeter vào số test chức năng.

Tất cả FR có ít nhất một test case PASS; không đồng nghĩa đáp ứng toàn bộ FR. NFR-03 và NFR-04 còn thiếu minh chứng hoàn chỉnh. ZAP PASS theo tiêu chí từng TC, không phải bảo đảm an toàn tuyệt đối. Hiệu năng chỉ kết luận trong phạm vi tải đo đã báo cáo; chưa xác minh lượt chạy theo cron.

## Truy vết và việc cần bổ sung

- `test-cases.csv` và `test-cases.xlsx`: giữ nguyên thiết kế, cập nhật cột Trạng thái.
- `rtm.csv` và tab RTM: giữ cột Đã phủ theo nghĩa thiết kế; bổ sung số PASS/FAIL/Chưa xác minh/Chưa chạy theo từng yêu cầu.
- `execution-trace.csv`: đường dẫn tương đối trong artifact và phương thức liên kết, cùng ghi chú về tiêu chí chưa xác minh.
- Nguồn: backend-reports.zip, ui-and-zap-reports.zip, summary.csv của Nightly performance #1; đối chiếu assertion từ mã test trong bộ nguồn dự án và các bản vá đã cung cấp. Không chạy lại test trong bước cập nhật tài liệu.
- Cần bổ sung TC-AUTH-008, TC-AUTH-011, TC-BOOK-010, TC-LOAN-014, TC-USB-001, TC-COMP-001 và TC-COMP-002 trước khi cập nhật PASS.
- `tools/gen_testcases.py` là công cụ sinh thiết kế ban đầu; không chạy lại ghi đè dữ liệu trạng thái nếu chưa tích hợp nguồn thực thi.
