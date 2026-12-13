# 2. Phạm vi, rủi ro và chiến lược kiểm thử (PI 1.2, 1.3)

## 2.1 Mức kiểm thử
| Mức | Đối tượng | Công cụ | Môi trường | Tiêu chí bắt đầu | Tiêu chí kết thúc |
|---|---|---|---|---|---|
| Unit | Service, JwtService | JUnit 5, Mockito (không CSDL) | Máy dev / CI, JVM | Code biên dịch được | 100% unit pass; coverage dòng toàn backend ≥ 60%, module ưu tiên ≥ 70% |
| Integration / API | Controller + Security + JPA + CSDL | RestAssured + SpringBootTest, H2 (MODE=MySQL) | CI job `backend` | Unit test pass | 100% API test pass; không lỗi S1/S2 mở |
| System (E2E) | UI → API → MySQL | Playwright (POM) trên docker compose | Docker: MySQL 8 + backend + nginx | Build image thành công | 100% UI test pass |
| Phi chức năng | Hiệu năng, bảo mật | JMeter, OWASP ZAP | Docker compose (+ `SEED_PERF=true`) | Hệ thống ổn định ở system test | p95 ≤ 2s & lỗi ≤ 1% ở 100 user; không lỗ hổng High |
| Acceptance | Luồng chính với đầu vào của giảng viên | Demo trực tiếp | Máy demo | Test report được duyệt | Giảng viên chấp nhận |

**Ưu tiên kiểm thử:** (1) đăng nhập/phân quyền, (2) đặt mượn, (3) trả sách, (4) tìm kiếm, (5) quản trị.

**Ngoài phạm vi:** thanh toán trực tuyến (tiền phạt chỉ tính, không thu), tích hợp bên thứ ba (SSO, email/SMS), gia hạn sách, đặt trước, mã vạch/RFID, kiểm thử trên thiết bị di động thật, khả năng chịu tải > 200 người dùng.

## 2.2 Phân tích rủi ro (xác suất 1–5 × ảnh hưởng 1–5)
| ID | Rủi ro | Xác suất | Ảnh hưởng | Điểm | Mức |
|---|---|---|---|---|---|
| R1 | Sai phân quyền (leo thang đặc quyền, IDOR) | 3 | 5 | 15 | Cao |
| R2 | Mất toàn vẹn dữ liệu mượn/trả (tồn kho sai, phạt sai) | 3 | 5 | 15 | Cao |
| R3 | Tranh chấp khi nhiều người cùng mượn một sách (bán lố) | 4 | 4 | 16 | Cao |
| R4 | Hiệu năng kém khi tải cao | 3 | 4 | 12 | Trung bình–Cao |
| R5 | Lỗ hổng bảo mật (SQLi, XSS, lộ token/mật khẩu) | 2 | 5 | 10 | Trung bình–Cao |

## 2.3 Chiến lược dựa trên rủi ro
- Rủi ro **Cao (≥ 15)**: bắt buộc có test case ở nhiều mức (unit + API + UI nếu có), tự động hóa, chạy ở mọi lần push, kèm test biên và test âm.
- Rủi ro **Trung bình–Cao (10–14)**: có test tự động ở API + công cụ chuyên dụng (JMeter / ZAP), chạy nightly hoặc mỗi PR.
- Rủi ro thấp: kiểm thử thủ công khi còn thời gian.

## 2.4 Ma trận rủi ro – test case – ưu tiên
| Rủi ro | Test case (xem `test-cases/test-cases.csv`) | Mức tự động hóa | Ưu tiên |
|---|---|---|---|
| R1 Phân quyền | TC-AUTH-001/008/009/014/017/018, TC-RBAC-001…007, TC-LOAN-006/015/016/018/019, TC-USER-003/004/005, TC-UI-003 | Unit + API + UI | P1 |
| R2 Toàn vẹn mượn/trả | TC-LOAN-001/003/004/005/007/009…014/017, TC-BOOK-006/007/009 | Unit + API + UI | P1 |
| R3 Tranh chấp | TC-LOAN-020 (10 luồng song song, khóa bi quan) | API đa luồng | P1 |
| R4 Hiệu năng | TC-PERF-001/002 | JMeter 10/50/100/200 | P2 |
| R5 Bảo mật | TC-AUTH-010/011/013/015/016, TC-SRCH-004, TC-BOOK-010, TC-USER-002, TC-SEC-001…003 | API + ZAP | P2 |
