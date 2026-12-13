# Kiểm tra bảo mật bổ sung (PI 3.2)

Các mục dưới đây được kiểm tự động trong `SecurityApiIT` / `AuthApiIT`; ZAP bổ sung quét động.

| Hạng mục | Cách kiểm | Kết quả mong đợi |
|---|---|---|
| Đăng nhập | `AuthApiIT.login_*` | Sai mật khẩu 401, tài khoản khóa 403 |
| Phân quyền | `SecurityApiIT.member_adminEndpoints_return403` | 403 |
| SQL injection | `SecurityApiIT.login_sqlInjection_returns401`, `BookApiIT.search_sqlInjectionKeyword_returnsEmpty` | Không lỗi 500, không lộ dữ liệu |
| XSS | `SecurityApiIT.xssPayload_storedAsData` + CSP/nosniff | Dữ liệu trả JSON, không thực thi |
| CSRF | API stateless dùng JWT ở header, tắt CSRF có chủ đích (xem `SecurityConfig`) | Không áp dụng; ghi rõ trong báo cáo |
| IDOR | `LoanApiIT.getLoan_otherMember_returns403`, `return_otherMembersLoan_returns403` | 403 |
| Truy cập trái phép | `SecurityApiIT.tamperedToken_returns401`, `lockedUser_existingToken_returns401` | 401 |

Quy trình ZAP: chạy `run-zap.sh` -> phân loại phát hiện (High/Medium/Low/Info) -> ghi bằng chứng -> tạo GitHub Issue
(nhãn `security`) -> sửa -> chạy lại và lưu cả báo cáo TRƯỚC và SAU khi sửa.
