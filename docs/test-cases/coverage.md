# Thống kê thiết kế và thực thi test case

Mốc đối chiếu: 14/12/2026; CI có minh chứng tại commit `64a9770`; hiệu năng từ Nightly performance #1 (manual).

## Độ bao phủ thiết kế

- Tổng test case thiết kế: **82** (yêu cầu tối thiểu 60).
- FR có ít nhất một test case thiết kế: **11/11 (100%)** (yêu cầu ≥ 80%), không đồng nghĩa hoàn thành kiểm thử mọi tiêu chí.
- 4/4 NFR có test case thiết kế.
- 76 test case liên kết trực tiếp với JUnit/Playwright (bổ sung TC-USB-001); 4 test case JMeter/ZAP; 2 test case tương thích kiểm thử thủ công.
- Phân loại: Dương 25, Âm 32, Biên 11, Bất thường 6, Hiệu năng 2, Bảo mật 3, Khả dụng 1, Tương thích 2.

## Trạng thái thực thi 82 test case thiết kế

| Trạng thái | Số lượng |
|---|---:|
| PASS | 81 |
| FAIL | 0 |
| Chưa xác minh | 1 |
| Chưa chạy | 0 |
| Tổng | 82 |

Tỷ lệ test case thiết kế có minh chứng PASS đầy đủ: **81/82 = 98.78%**. Không tính các trường hợp thiếu minh chứng vào PASS. Chưa xác minh = đã có minh chứng một phần nhưng chưa đủ tiêu chí; Chưa chạy = chưa có minh chứng hoàn chỉnh cho kịch bản thiết kế (không khẳng định chưa từng thử một phần).

## Kết quả thực thi tự động riêng biệt

JUnit/Playwright: 61 unit + 97 API + 19 UI = **177/177 PASS**, 0 fail/skip. Đây là số phương thức/lượt test thực thi, không phải số test case thiết kế. Không cộng 177 vào 82 hoặc cộng mẫu JMeter vào số test chức năng.

Tất cả FR có ít nhất một test case PASS; không đồng nghĩa đáp ứng toàn bộ FR. NFR-04 còn thiếu xác nhận đầy đủ về đa trình duyệt (TC-COMP-001). ZAP PASS theo tiêu chí từng TC, không phải bảo đảm an toàn tuyệt đối. Hiệu năng chỉ kết luận trong phạm vi tải đo đã báo cáo; chưa xác minh lượt chạy theo cron.

## Truy vết và việc cần bổ sung

- `test-cases.csv` và `test-cases.xlsx`: giữ nguyên thiết kế, cập nhật cột Trạng thái.
- `rtm.csv` và tab RTM: giữ cột Đã phủ theo nghĩa thiết kế; bổ sung số PASS/FAIL/Chưa xác minh/Chưa chạy theo từng yêu cầu.
- `execution-trace.csv`: đường dẫn tương đối trong artifact và phương thức liên kết, cùng ghi chú về tiêu chí chưa xác minh.
- Nguồn: backend-reports(1).zip, ui-and-zap-reports(1).zip, summary.csv của Nightly performance #1; đối chiếu assertion từ mã test trong bộ nguồn dự án và các bản vá đã cung cấp. Không chạy lại test trong bước cập nhật tài liệu.
- 5 TC API bổ sung PASS theo TraceabilityApiIT; Responsive PASS theo kiểm tra thủ công do sinh viên xác nhận (ảnh Mobile, không ảnh Tablet/Desktop). TC-COMP-001 chưa có đủ kết quả Chrome/Firefox/Edge, không đánh dấu PASS.
- `tools/gen_testcases.py` là công cụ sinh thiết kế ban đầu; không chạy lại ghi đè dữ liệu trạng thái nếu chưa tích hợp nguồn thực thi.
