# 1. Phân tích yêu cầu và kiến trúc (PI 1.1)

## 1.1 Hệ thống kiểm thử
Hệ thống quản lý thư viện trực tuyến: backend **Spring Boot 3.2 (Java 17)**, frontend **React 18 (Vite)**, CSDL **MySQL 8**.
- Mã nguồn: `<điền link GitHub>` — commit nộp: `<điền SHA>` — hướng dẫn chạy: `README.md`.
- **Phần do sinh viên tự xây dựng:** toàn bộ backend (`backend/src/main`), frontend (`frontend/src`) và bộ kiểm thử. *(Đề cương cho phép tự xây dựng bản tối thiểu; ghi rõ như vậy trong báo cáo.)*

## 1.2 Yêu cầu chức năng (5 nhóm bắt buộc + quản lý sách)
| Mã | Nhóm | Yêu cầu | Ưu tiên |
|---|---|---|---|
| FR-01 | Quản lý người dùng | Đăng ký hội viên; username 3–50 ký tự, mật khẩu ≥ 6, email hợp lệ, không trùng | Cao |
| FR-02 | Phân quyền | Đăng nhập, cấp JWT 1 giờ; tài khoản khóa không đăng nhập được | Cao |
| FR-03 | Phân quyền | 3 vai trò ADMIN / LIBRARIAN / MEMBER; ma trận quyền ở mục 1.5 | Cao |
| FR-04 | Tìm kiếm sách | Tìm theo từ khóa (tên, tác giả, ISBN), lọc thể loại, phân trang (tối đa 100/trang) | Cao |
| FR-05 | Tìm kiếm sách | Xem chi tiết sách và số bản còn lại | Trung bình |
| FR-06 | Quản trị | Thủ thư/Admin thêm, sửa, xóa sách; không xóa sách đang được mượn | Trung bình |
| FR-07 | Đặt mượn | Mượn sách còn bản; hạn trả = ngày mượn + 14 ngày; giảm tồn kho | Cao |
| FR-08 | Trả sách | Trả sách, tăng tồn kho, phạt 5.000đ/ngày trễ; chỉ chủ phiếu hoặc nhân viên được trả | Cao |
| FR-09 | Trả sách | Xem phiếu mượn của mình; nhân viên xem tất cả | Trung bình |
| FR-10 | Quản lý người dùng | Admin xem danh sách, đổi vai trò, khóa/mở khóa (không tự đổi/khóa mình) | Cao |
| FR-11 | Đặt mượn | Tối đa 5 sách đang mượn; không mượn trùng cùng cuốn | Cao |

## 1.3 Yêu cầu phi chức năng
| Mã | Loại | Yêu cầu | Cách đo |
|---|---|---|---|
| NFR-01 | Hiệu năng | 100 người dùng đồng thời, ramp-up 60s: p95 ≤ 2s, lỗi ≤ 1%; thử thêm 10/50/200 | JMeter (.jtl, HTML) |
| NFR-02 | Bảo mật | Mật khẩu băm BCrypt; JWT ký HMAC; header CSP/nosniff/X-Frame; chống SQLi (tham số hóa), IDOR, XSS; không lộ stack trace | ZAP, SecurityApiIT |
| NFR-03 | Khả dụng | Thông báo lỗi rõ ràng dạng JSON `{status,message}`; endpoint `/actuator/health` | Kiểm thử thủ công + tự động |
| NFR-04 | Tương thích | Chrome, Firefox, Edge bản mới; màn hình 360–1920px; Java 17; MySQL 8.0 | Kiểm thử thủ công (ảnh chụp) |

## 1.4 Kiến trúc
```
Trình duyệt ── React SPA (nginx :3000, proxy /api) ──► Spring Boot :8080 ──► MySQL :3306
                                                        │  controller → service → repository (JPA)
                                                        └─ SecurityFilterChain + JwtAuthFilter (stateless)
```
Điểm kiểm thử quan trọng: `LoanService` (khóa bi quan `SELECT … FOR UPDATE` trên bảng `books` khi mượn/trả), `JwtAuthFilter` (nạp lại user từ CSDL ở mỗi request nên khóa tài khoản có hiệu lực ngay).

## 1.5 Ma trận phân quyền
| Endpoint | Ẩn danh | MEMBER | LIBRARIAN | ADMIN |
|---|---|---|---|---|
| POST /api/auth/register, /login | ✔ | ✔ | ✔ | ✔ |
| GET /api/books/** | ✘ | ✔ | ✔ | ✔ |
| POST/PUT/DELETE /api/books/** | ✘ | ✘ | ✔ | ✔ |
| POST /api/loans, POST /api/loans/{id}/return | ✘ | ✔ (phiếu của mình) | ✔ (mọi phiếu) | ✔ |
| GET /api/loans/my, GET /api/loans/{id} | ✘ | ✔ (của mình) | ✔ | ✔ |
| GET /api/loans (tất cả) | ✘ | ✘ | ✔ | ✔ |
| GET /api/users/me | ✘ | ✔ | ✔ | ✔ |
| /api/users/** còn lại | ✘ | ✘ | ✘ | ✔ |

## 1.6 Danh sách API
Sinh tự động và luôn đúng với mã nguồn: `http://localhost:8080/v3/api-docs` (OpenAPI) và `/swagger-ui.html`.

## 1.7 Lược đồ CSDL
```
users(id PK, username UQ, password, full_name, email UQ, role, active)
books(id PK, isbn UQ, title, author, category, total_copies, available_copies)   IDX(category), IDX(title)
loans(id PK, user_id FK→users, book_id FK→books, borrow_date, due_date, return_date, status, fine)   IDX(user_id,status), IDX(book_id,status)
```
Quan hệ: users 1—N loans N—1 books. Tài khoản mẫu: `admin/Admin@123`, `librarian/Lib@12345`, `member1/Member@123`, `member2/Member@123`.
