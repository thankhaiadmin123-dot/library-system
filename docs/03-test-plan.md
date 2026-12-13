# TEST PLAN — Hệ thống quản lý thư viện trực tuyến

| Mục | Nội dung |
|---|---|
| Phiên bản | 1.0 |
| Ngày cập nhật | 23/11/2026 |
| Người lập | Thân Duy Khải (DTC235200391, CNTT K22G) |
| Người phê duyệt | TS. Vũ Huy Lượng — *chờ ký duyệt* |

## 1. Mục tiêu
Đánh giá chất lượng và mức sẵn sàng phát hành của hệ thống quản lý thư viện trực tuyến thông qua kiểm thử tự động (unit, API, UI), hiệu năng, bảo mật cơ bản và phân tích mã nguồn; mọi số liệu lấy từ lần chạy thật.

## 2. Phạm vi
Trong phạm vi: 11 yêu cầu chức năng FR-01…FR-11 và 4 yêu cầu phi chức năng (xem `01-phan-tich-yeu-cau.md`). Ngoài phạm vi: xem `02-rui-ro-va-chien-luoc.md` §2.1. Chiến lược theo rủi ro: §2.3.

## 3. Nguồn lực
1 sinh viên thực hiện (10 tuần), 1 giảng viên hướng dẫn. Máy chạy: ≥ 8GB RAM, Docker, JDK 17, Node 20; GitHub Actions (runner `ubuntu-latest`).

## 4. Tiến độ
| Tuần | Công việc | Sản phẩm |
|---|---|---|
| 1 | Khảo sát hệ thống, chốt phạm vi, môi trường | Báo cáo khảo sát, link mã nguồn |
| 2 | Phân tích yêu cầu, rủi ro, chiến lược | Bảng yêu cầu, rủi ro |
| 3 | Test Plan, Scenario, Test Case, RTM | Tài liệu kiểm thử v1 |
| 4 | Môi trường, dữ liệu test, unit test | Bộ unit test |
| 5 | API test, UI test, ổn định | Chạy bằng 1 lệnh |
| 6 | JaCoCo, SonarQube | Báo cáo coverage/Sonar |
| 7 | JMeter 10/50/100/200 | .jtl, HTML, phân tích điểm nghẽn |
| 8 | ZAP, ghi nhận và sửa lỗi, chạy lại | Báo cáo ZAP trước/sau, danh sách lỗi |
| 9 | GitHub Actions, artifact, branch protection | Link run |
| 10 | Test Report, báo cáo, demo | Báo cáo hoàn chỉnh |

## 5. Môi trường
| Môi trường | Cấu hình |
|---|---|
| Dev/Unit/API | JDK 17, Maven 3.9, H2 (MODE=MySQL) |
| System/E2E/Perf/Security | Docker Compose: MySQL 8.0, backend (Spring Boot), frontend (nginx) |
| CI | GitHub Actions `ubuntu-latest`, Playwright Chromium, JMeter 5.6.3, ZAP stable |

## 6. Dữ liệu kiểm thử
Dữ liệu nền do `DataInitializer` nạp (4 tài khoản, 20 sách). Mỗi test tự sinh dữ liệu riêng bằng mã ngẫu nhiên (username, ISBN, tên sách) nên độc lập và chạy lại được. Hiệu năng: `SEED_PERF=true` nạp `perf001…perf200` và 10 sách PERF (100.000 bản/sách).

## 7. Tiêu chí vào / ra
Xem bảng mức kiểm thử ở `02-rui-ro-va-chien-luoc.md` §2.1. **Tiêu chí phát hành:** pass 100% test tự động; line coverage ≥ 60% (module ưu tiên ≥ 70%); Quality Gate đạt; p95 ≤ 2s và lỗi ≤ 1% ở 100 user; không lỗ hổng ZAP mức High còn mở; không lỗi S1/S2 mở.

## 8. Rủi ro của dự án kiểm thử
| Rủi ro | Giảm thiểu |
|---|---|
| UI test không ổn định (flaky) | Dữ liệu độc lập, `data-testid`, retry 1 lần trên CI |
| Máy yếu làm sai lệch số liệu hiệu năng | Chạy trên cùng cấu hình, ghi rõ cấu hình máy trong báo cáo |
| Quét ZAP tạo nhiều dữ liệu rác | Dùng CSDL docker dùng một lần (`down -v`) |

## 9. Công cụ
JUnit 5, Mockito, RestAssured, Playwright, JaCoCo, JMeter, OWASP ZAP, SonarQube, GitHub Actions, GitHub Issues.

## 10. Sản phẩm bàn giao
Mã nguồn + bộ test; Test Plan; test case + RTM; kết quả JUnit/Playwright; báo cáo JaCoCo; `.jtl` + báo cáo HTML JMeter; báo cáo ZAP (trước/sau sửa); báo cáo SonarQube; danh sách lỗi; link pipeline + artifact; Test Report; quyển báo cáo.
