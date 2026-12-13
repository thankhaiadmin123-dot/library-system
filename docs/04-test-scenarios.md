# Test Scenario cho các luồng chính (PI 2.2)

| Mã | Luồng | Tóm tắt kịch bản | Test case liên quan |
|---|---|---|---|
| TS-01 | Đăng ký → đăng nhập → phân quyền | Khách đăng ký, đăng nhập, bị chặn khỏi trang Quản trị, đăng xuất | TC-AUTH-001/009, TC-RBAC-007, TC-UI-001/004/005 |
| TS-02 | Tìm kiếm sách | Đăng nhập, tìm theo từ khóa, lọc thể loại, chuyển trang, xem chi tiết; thử từ khóa không có kết quả | TC-SRCH-001…007, TC-BOOK-001/002 |
| TS-03 | Đặt mượn | Hội viên tìm sách, mượn, thấy tồn kho giảm và phiếu "Đang mượn"; thử mượn sách hết, mượn trùng, mượn cuốn thứ 6 | TC-LOAN-001…009 |
| TS-04 | Trả sách và tiền phạt | Trả đúng hạn (0đ), trễ 1 ngày (5.000đ), trễ 3 ngày (15.000đ); trả lần hai bị từ chối; tồn kho phục hồi | TC-LOAN-010…014, 017 |
| TS-05 | Quản trị sách và người dùng | Thủ thư thêm/sửa/xóa sách (không xóa sách đang mượn); Admin đổi quyền, khóa tài khoản và tài khoản bị chặn ngay | TC-BOOK-003…011, TC-USER-001…006 |
| TS-06 | Tranh chấp & bảo mật quyền sở hữu | 10 người mượn cùng lúc sách 3 bản; hội viên B cố xem/trả phiếu của A (IDOR) | TC-LOAN-015/018/020 |

Kỹ thuật thiết kế áp dụng: phân vùng tương đương (đăng ký/tìm kiếm), phân tích giá trị biên (mật khẩu 5/6 ký tự, 0 bản, cuốn thứ 5/6, trễ 0/1 ngày, size/page), bảng quyết định (quyền × vai trò × endpoint; trạng thái tài khoản × đăng nhập), dữ liệu bất thường (SQLi, XSS, token giả, giá trị enum sai).
