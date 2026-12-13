#!/usr/bin/env python3
"""Sinh docs/test-cases/test-cases.csv, rtm.csv, coverage.md từ danh sách test case bên dưới.
Cột 'Trạng thái' mặc định 'Chưa chạy' - cập nhật theo kết quả chạy thật (JUnit XML / Playwright)."""
import csv, os
from collections import defaultdict

REQS = {
 "FR-01": "Đăng ký tài khoản hội viên", "FR-02": "Đăng nhập / cấp JWT", "FR-03": "Phân quyền theo vai trò (ADMIN/LIBRARIAN/MEMBER)",
 "FR-04": "Tìm kiếm sách (từ khóa, thể loại, phân trang)", "FR-05": "Xem chi tiết sách", "FR-06": "Quản lý danh mục sách (CRUD)",
 "FR-07": "Đặt mượn sách", "FR-08": "Trả sách và tính tiền phạt", "FR-09": "Xem lịch sử/phiếu mượn", "FR-10": "Quản lý người dùng (đổi quyền, khóa)",
 "FR-11": "Giới hạn mượn và chống mượn trùng",
 "NFR-01": "Hiệu năng: p95 ≤ 2s, lỗi ≤ 1% ở 100 người dùng", "NFR-02": "Bảo mật cơ bản (OWASP)", "NFR-03": "Khả dụng / thông báo lỗi rõ ràng", "NFR-04": "Tương thích trình duyệt/màn hình",
}
A = "AuthApiIT"; B = "BookApiIT"; L = "LoanApiIT"; S = "SecurityApiIT"; U = "UserApiIT"
# id, req, loại, tiêu đề, tiền điều kiện, bước, dữ liệu, kết quả mong đợi, ưu tiên, kỹ thuật, tự động hóa, rủi ro
T = [
("TC-AUTH-001","FR-01","Dương","Đăng ký dữ liệu hợp lệ","Chưa có tài khoản","POST /api/auth/register","user mới, pw Pass@123","201, role=MEMBER, không trả password","Cao","Phân vùng tương đương",A+"#register_validData_returns201","R1"),
("TC-AUTH-002","FR-01","Âm","Đăng ký trùng username","Đã có username","Đăng ký lại cùng username","username đã tồn tại","409","Cao","Phân vùng tương đương",A+"#register_duplicateUsername_returns409",""),
("TC-AUTH-003","FR-01","Âm","Đăng ký trùng email","Đã có email","Đăng ký email đã dùng","email đã tồn tại","409","Trung bình","Phân vùng tương đương",A+"#register_duplicateEmail_returns409",""),
("TC-AUTH-004","FR-01","Âm","Email sai định dạng","-","Đăng ký email 'khong-phai-email'","email lỗi","400","Trung bình","Phân vùng tương đương",A+"#register_invalidEmail_returns400",""),
("TC-AUTH-005","FR-01","Biên","Mật khẩu 5 ký tự (dưới biên)","-","Đăng ký pw 12345","pw=5 ký tự","400","Cao","Giá trị biên",A+"#register_passwordLength5_returns400",""),
("TC-AUTH-006","FR-01","Biên","Mật khẩu 6 ký tự (đúng biên)","-","Đăng ký pw 123456","pw=6 ký tự","201","Cao","Giá trị biên",A+"#register_passwordLength6_returns201",""),
("TC-AUTH-007","FR-01","Biên","Username 2 ký tự","-","Đăng ký username 'ab'","username=2 ký tự","400","Trung bình","Giá trị biên",A+"#register_usernameTooShort_returns400",""),
("TC-AUTH-008","FR-01","Bất thường","Tự đăng ký luôn là MEMBER","-","Đăng ký, xem role","-","role=MEMBER; không thể tự chọn ADMIN","Cao","Bảng quyết định",A+"#register_validData_returns201","R1"),
("TC-AUTH-009","FR-02","Dương","Đăng nhập đúng","Tài khoản member1","POST /api/auth/login","member1/Member@123","200, có token, role=MEMBER","Cao","Phân vùng tương đương",A+"#login_validCredentials_returnsToken","R1"),
("TC-AUTH-010","FR-02","Âm","Đăng nhập sai mật khẩu","member1","Đăng nhập pw sai","pw sai","401","Cao","Bảng quyết định",A+"#login_wrongPassword_returns401","R5"),
("TC-AUTH-011","FR-02","Âm","Đăng nhập user không tồn tại","-","Đăng nhập user lạ","user lạ","401 (thông báo không lộ user có tồn tại hay không)","Trung bình","Bảng quyết định",A+"#login_unknownUser_returns401","R5"),
("TC-AUTH-012","FR-02","Âm","Thiếu trường bắt buộc","-","Đăng nhập thiếu password","chỉ có username","400","Trung bình","Phân vùng tương đương",A+"#login_missingFields_returns400",""),
("TC-AUTH-013","FR-02","Bất thường","Đăng nhập SQL injection","-","username=\"admin' --\"","payload SQLi","401, không 500","Cao","Dữ liệu bất thường",S+"#login_sqlInjection_returns401","R5"),
("TC-AUTH-014","FR-02","Âm","Tài khoản bị khóa không đăng nhập được","Admin đã khóa user","Đăng nhập","user bị khóa","403",  "Cao","Bảng quyết định",U+"#lock_user_blocksLogin","R1"),
("TC-AUTH-015","FR-02","Âm","Token bị sửa chữ ký","Có token hợp lệ","Gọi API với token+'x'","token giả","401","Cao","Dữ liệu bất thường",S+"#tamperedToken_returns401","R5"),
("TC-AUTH-016","FR-02","Âm","Token hết hạn","-","Parse token phát hành 2h trước","token hết hạn","JwtException (unit)","Cao","Giá trị biên","JwtServiceTest#expiredToken_throws","R5"),
("TC-AUTH-017","FR-02","Âm","Token của tài khoản vừa bị khóa","Có token, admin khóa user","Dùng token cũ","token cũ","401","Cao","Bảng quyết định",S+"#lockedUser_existingToken_returns401","R1"),
("TC-AUTH-018","FR-03","Âm","Gọi API không token","-","GET /api/books không header","-","401","Cao","Phân vùng tương đương",B+"#search_withoutToken_returns401","R1"),
("TC-RBAC-001","FR-03","Âm","Hội viên không tạo được sách","Đăng nhập MEMBER","POST /api/books","-","403","Cao","Bảng quyết định",B+"#create_asMember_returns403","R1"),
("TC-RBAC-002","FR-03","Dương","Thủ thư tạo được sách","Đăng nhập LIBRARIAN","POST /api/books","sách hợp lệ","201","Cao","Bảng quyết định",B+"#create_asLibrarian_returns201","R1"),
("TC-RBAC-003","FR-03","Âm","Hội viên không xem danh sách user","MEMBER","GET /api/users","-","403","Cao","Bảng quyết định",S+"#member_adminEndpoints_return403","R1"),
("TC-RBAC-004","FR-03","Âm","Hội viên không đổi quyền / khóa user","MEMBER","PUT role, PUT active","-","403 cả hai","Cao","Bảng quyết định",S+"#member_adminEndpoints_return403","R1"),
("TC-RBAC-005","FR-03","Âm","Hội viên không xem toàn bộ phiếu mượn","MEMBER","GET /api/loans","-","403","Cao","Bảng quyết định",L+"#allLoans_asMember_returns403","R1"),
("TC-RBAC-006","FR-03","Dương","Thủ thư xem toàn bộ phiếu mượn","LIBRARIAN","GET /api/loans","-","200","Trung bình","Bảng quyết định",L+"#allLoans_asLibrarian_returns200","R1"),
("TC-RBAC-007","FR-03","Âm","Hội viên không thấy menu Quản trị và bị chặn /admin","MEMBER đăng nhập UI","Vào /admin","-","Chuyển về /books","Cao","Bảng quyết định","auth.spec.js#UI-05","R1"),
("TC-SRCH-001","FR-04","Dương","Tìm theo từ khóa","Có sách trùng khóa","GET /api/books?keyword=","keyword duy nhất","Chỉ sách khớp","Cao","Phân vùng tương đương",B+"#search_byKeyword_returnsOnlyMatches",""),
("TC-SRCH-002","FR-04","Dương","Lọc theo thể loại","2 sách cùng thể loại","GET ?category=","category","Đúng 2 sách","Trung bình","Phân vùng tương đương",B+"#search_byCategory_filtersResults",""),
("TC-SRCH-003","FR-04","Biên","Phân trang 3 sách, size=2","3 sách cùng thể loại","Trang 0 và trang 1","size=2","Trang 0: 2, trang 1: 1, totalPages=2","Trung bình","Giá trị biên",B+"#search_pagination_splitsPages",""),
("TC-SRCH-004","FR-04","Bất thường","Từ khóa chứa SQL injection","-","keyword=\"' OR '1'='1' --\"","payload SQLi","200, 0 kết quả","Cao","Dữ liệu bất thường",B+"#search_sqlInjectionKeyword_returnsEmpty","R5"),
("TC-SRCH-005","FR-04","Biên","size=1000, page=-3 được chuẩn hóa","-","Gọi service search","size=1000,page=-3","size=100, page=0","Thấp","Giá trị biên","BookServiceTest#search_blankFilters_passNull",""),
("TC-SRCH-006","FR-04","Dương","Tìm trên giao diện","Có sách","Nhập tên sách, bấm Tìm","tên sách","1 dòng kết quả","Cao","Phân vùng tương đương","loan.spec.js#UI-07",""),
("TC-SRCH-007","FR-04","Âm","Tìm không có kết quả trên UI","-","Nhập từ khóa lạ","từ khóa lạ","Hiện thông báo không tìm thấy","Trung bình","Phân vùng tương đương","loan.spec.js#UI-08",""),
("TC-BOOK-001","FR-05","Dương","Xem chi tiết sách","Có sách","GET /api/books/{id}","id hợp lệ","200","Trung bình","Phân vùng tương đương",B+"#getById_existing_returns200",""),
("TC-BOOK-002","FR-05","Âm","Xem sách không tồn tại","-","GET id lớn","999999999","404","Trung bình","Phân vùng tương đương",B+"#getById_missing_returns404",""),
("TC-BOOK-003","FR-06","Âm","Tạo sách trùng ISBN","Đã có ISBN","POST cùng ISBN","ISBN trùng","409","Trung bình","Phân vùng tương đương",B+"#create_duplicateIsbn_returns409",""),
("TC-BOOK-004","FR-06","Biên","Tạo sách 0 bản","-","POST totalCopies=0","0","400","Cao","Giá trị biên",B+"#create_zeroCopies_returns400",""),
("TC-BOOK-005","FR-06","Âm","Tạo sách thiếu tên","-","POST title rỗng","title=\"\"","400","Trung bình","Phân vùng tương đương",B+"#create_missingTitle_returns400",""),
("TC-BOOK-006","FR-06","Dương","Cập nhật sách tăng số bản","Sách còn 1/5","PUT totalCopies=7","7","available tăng tương ứng = 3","Trung bình","Phân vùng tương đương","BookServiceTest#update_increaseTotal_increasesAvailable","R2"),
("TC-BOOK-007","FR-06","Biên","Giảm tổng số bản dưới số đang mượn","Sách 5 bản, 4 đang mượn","PUT totalCopies=3","3","400","Cao","Giá trị biên","BookServiceTest#update_reduceBelowBorrowed_throws400","R2"),
("TC-BOOK-008","FR-06","Dương","Xóa sách không có phiếu mượn","Sách chưa ai mượn","DELETE","-","204; GET sau đó 404","Trung bình","Phân vùng tương đương",B+"#delete_withoutLoans_returns204",""),
("TC-BOOK-009","FR-06","Âm","Xóa sách đang có người mượn","Có phiếu BORROWED","DELETE","-","409","Cao","Bảng quyết định",B+"#delete_withActiveLoan_returns409","R2"),
("TC-BOOK-010","FR-06","Bất thường","Tên sách chứa mã XSS","-","Tạo sách title=<script>…","payload XSS","Lưu như dữ liệu, trả JSON, có CSP/nosniff","Trung bình","Dữ liệu bất thường",S+"#xssPayload_storedAsData","R5"),
("TC-BOOK-011","FR-06","Dương","Thủ thư thêm sách qua giao diện","LIBRARIAN","Quản trị > nhập form > Thêm","sách mới","Báo 'Đã thêm sách'; hội viên tìm thấy","Trung bình","Phân vùng tương đương","loan.spec.js#UI-12",""),
("TC-LOAN-001","FR-07","Dương","Mượn sách còn bản","Sách còn bản","POST /api/loans","bookId","201, BORROWED, còn lại giảm 1","Cao","Phân vùng tương đương",L+"#borrow_available_returns201","R2"),
("TC-LOAN-002","FR-07","Âm","Mượn sách không tồn tại","-","POST bookId lạ","999999999","404","Trung bình","Phân vùng tương đương",L+"#borrow_unknownBook_returns404",""),
("TC-LOAN-003","FR-07","Âm","Mượn sách đã hết bản","Sách 1 bản đã bị mượn","Người khác mượn","-","409","Cao","Giá trị biên",L+"#borrow_noCopies_returns409","R2"),
("TC-LOAN-004","FR-11","Âm","Mượn cùng cuốn hai lần","Đang mượn cuốn X","Mượn X lần nữa","-","409","Cao","Bảng quyết định",L+"#borrow_sameBookTwice_returns409","R2"),
("TC-LOAN-005","FR-11","Biên","Mượn cuốn thứ 5 (đúng biên) và thứ 6","Đã mượn 0","Mượn 5 cuốn rồi cuốn thứ 6","6 sách","5 cuốn đầu 201; cuốn 6 → 409, tồn kho không đổi","Cao","Giá trị biên",L+"#borrow_sixthBook_returns409","R2"),
("TC-LOAN-006","FR-07","Âm","Mượn không token","-","POST không header","-","401","Cao","Phân vùng tương đương",L+"#borrow_withoutToken_returns401","R1"),
("TC-LOAN-007","FR-07","Dương","Mượn trên giao diện","Hội viên đăng nhập","Tìm sách > Mượn","sách 2 bản","'Mượn sách thành công', 1/2, có trong 'Sách đang mượn'","Cao","Phân vùng tương đương","loan.spec.js#UI-09","R2"),
("TC-LOAN-008","FR-07","Biên","Sách hết bản: nút Mượn bị khóa","Sách 1 bản đã bị mượn","Mở danh sách bằng hội viên khác","-","Nút bị vô hiệu","Trung bình","Giá trị biên","loan.spec.js#UI-10",""),
("TC-LOAN-009","FR-07","Dương","Hạn trả = ngày mượn + 14","Clock cố định","Mượn","-","dueDate = hôm nay + 14","Trung bình","Giá trị biên","LoanServiceTest#borrow_success_decrementsStock","R2"),
("TC-LOAN-010","FR-08","Dương","Trả sách đúng hạn","Có phiếu BORROWED","POST /{id}/return","-","200, RETURNED, fine=0, tồn kho +1","Cao","Phân vùng tương đương",L+"#return_ownLoan_restoresCopy","R2"),
("TC-LOAN-011","FR-08","Biên","Trễ 1 ngày bị phạt 5.000đ","due = hôm qua","Trả sách","-","fine=5000","Cao","Giá trị biên","LoanServiceTest#fine_boundaryOneDayLate_is5000","R2"),
("TC-LOAN-012","FR-08","Biên","Trả đúng ngày hết hạn không phạt","due = hôm nay","Trả sách","-","fine=0","Cao","Giá trị biên","LoanServiceTest#fine_dueToday_isZero","R2"),
("TC-LOAN-013","FR-08","Dương","Trễ 3 ngày phạt 15.000đ","due = hôm nay-3","Trả sách","-","fine=15000","Cao","Giá trị biên","LoanServiceTest#return_overdue_calculatesFine","R2"),
("TC-LOAN-014","FR-08","Âm","Trả hai lần","Đã trả","Trả lại","-","409, tồn kho không tăng thêm","Cao","Phân vùng tương đương",L+"#return_twice_returns409","R2"),
("TC-LOAN-015","FR-08","Âm","Hội viên trả hộ phiếu người khác (IDOR)","Phiếu của A","B gọi return","id phiếu của A","403","Cao","Bảng quyết định",L+"#return_otherMembersLoan_returns403","R1"),
("TC-LOAN-016","FR-08","Dương","Thủ thư trả hộ hội viên","LIBRARIAN","Gọi return","-","200","Trung bình","Bảng quyết định",L+"#return_byLibrarian_returns200","R1"),
("TC-LOAN-017","FR-08","Dương","Trả sách trên giao diện","Có phiếu BORROWED","Sách đang mượn > Trả sách","-","'Trả sách thành công', trạng thái 'Đã trả'","Cao","Phân vùng tương đương","loan.spec.js#UI-11","R2"),
("TC-LOAN-018","FR-09","Âm","Xem phiếu của người khác (IDOR)","Phiếu của A","B GET /api/loans/{id}","-","403","Cao","Bảng quyết định",L+"#getLoan_otherMember_returns403","R1"),
("TC-LOAN-019","FR-09","Dương","Danh sách phiếu của tôi chỉ gồm phiếu của mình","A và B đều có phiếu","A GET /my","-","Chỉ phiếu của A","Cao","Phân vùng tương đương",L+"#myLoans_returnsOnlyOwn","R1"),
("TC-LOAN-020","FR-07","Bất thường","10 người cùng mượn sách còn 3 bản","Sách 3 bản, 10 hội viên","Gửi đồng thời 10 yêu cầu","10 luồng","Đúng 3 × 201, 7 × 409, còn lại = 0","Cao","Dữ liệu bất thường",L+"#borrow_concurrent_neverOversells","R3"),
("TC-USER-001","FR-10","Dương","Admin xem danh sách người dùng","ADMIN","GET /api/users","-","200, ≥ 4 user","Trung bình","Phân vùng tương đương",U+"#list_asAdmin_returns200",""),
("TC-USER-002","FR-10","Dương","Xem hồ sơ của tôi, không lộ mật khẩu","MEMBER","GET /api/users/me","-","200, không có trường password","Cao","Phân vùng tương đương",S+"#me_doesNotExposePassword","R5"),
("TC-USER-003","FR-10","Dương","Admin đổi quyền hội viên → thủ thư","ADMIN","PUT role=LIBRARIAN","-","200, role mới","Cao","Phân vùng tương đương",U+"#changeRole_valid_returns200","R1"),
("TC-USER-004","FR-10","Âm","Admin tự đổi quyền của mình","ADMIN","PUT role cho chính mình","-","400","Cao","Bảng quyết định",U+"#changeRole_self_returns400","R1"),
("TC-USER-005","FR-10","Bất thường","Giá trị quyền không hợp lệ","ADMIN","PUT role=SUPERMAN","SUPERMAN","400","Trung bình","Dữ liệu bất thường",U+"#changeRole_invalidValue_returns400","R1"),
("TC-USER-006","FR-10","Âm","Khóa user không tồn tại","ADMIN","PUT active cho id lạ","999999999","404","Thấp","Phân vùng tương đương",U+"#lock_unknownUser_returns404",""),
("TC-UI-001","FR-02","Dương","UI: đăng nhập đúng","-","Nhập member1/Member@123","-","Vào /books, thấy tên người dùng","Cao","Phân vùng tương đương","auth.spec.js#UI-01",""),
("TC-UI-002","FR-02","Âm","UI: đăng nhập sai","-","Nhập sai mật khẩu","-","Thông báo lỗi, ở /login","Cao","Phân vùng tương đương","auth.spec.js#UI-02",""),
("TC-UI-003","FR-03","Âm","UI: chưa đăng nhập vào /books","-","Mở /books","-","Chuyển về /login","Cao","Phân vùng tương đương","auth.spec.js#UI-03","R1"),
("TC-UI-004","FR-01","Dương","UI: đăng ký rồi tự đăng nhập","-","Đăng ký tài khoản mới","-","Vào /books","Trung bình","Phân vùng tương đương","auth.spec.js#UI-04",""),
("TC-UI-005","FR-02","Dương","UI: đăng xuất","Đã đăng nhập","Bấm Đăng xuất","-","Về /login; /books bị chặn","Trung bình","Phân vùng tương đương","auth.spec.js#UI-06",""),
("TC-PERF-001","NFR-01","Hiệu năng","Tìm → mượn → trả với 100 người dùng, ramp-up 60s","SEED_PERF=true","performance/run-perf.sh … 100","100 VU","p95 ≤ 2000ms, lỗi ≤ 1% mỗi luồng","Cao","Kiểm thử tải","JMeter: library-load-test.jmx","R4"),
("TC-PERF-002","NFR-01","Hiệu năng","Các mức tải 10/50/200","SEED_PERF=true","run-perf.sh với 10 50 200","10/50/200 VU","Ghi nhận p95, lỗi; tìm điểm nghẽn","Trung bình","Kiểm thử tải","JMeter: library-load-test.jmx","R4"),
("TC-SEC-001","NFR-02","Bảo mật","ZAP baseline giao diện web","Stack chạy","security/run-zap.sh","-","Không có High; Medium có phương án xử lý","Cao","Quét động","ZAP: baseline.html/json","R5"),
("TC-SEC-002","NFR-02","Bảo mật","ZAP API scan có xác thực","Stack chạy, JWT","run-zap.sh (bước 2)","-","Không có High; phân loại các phát hiện","Cao","Quét động","ZAP: api-auth.html/json","R5"),
("TC-SEC-003","NFR-02","Bảo mật","Header bảo mật có mặt","-","GET /api/books","-","nosniff, X-Frame-Options, CSP","Trung bình","Phân vùng tương đương",S+"#responses_includeSecurityHeaders","R5"),
("TC-USB-001","NFR-03","Khả dụng","Thông báo lỗi rõ ràng, không lộ stack trace","-","Gây lỗi 400/404/409","-","JSON {status,message}, không có stack","Trung bình","Phân vùng tương đương","Kiểm thử thủ công + GlobalExceptionHandler",""),
("TC-COMP-001","NFR-04","Tương thích","Chrome/Firefox/Edge bản mới nhất","Stack chạy","Đăng nhập, tìm, mượn, trả","-","Hoạt động như nhau","Trung bình","Phân vùng tương đương","Thủ công (ghi ảnh)",""),
("TC-COMP-002","NFR-04","Tương thích","Màn hình 360px, 768px, 1920px","Stack chạy","Đổi kích thước cửa sổ","-","Không vỡ bố cục","Thấp","Giá trị biên","Thủ công (ghi ảnh)",""),
]
HDR = ["ID","Yêu cầu","Loại","Tiêu đề","Tiền điều kiện","Các bước","Dữ liệu","Kết quả mong đợi","Ưu tiên","Kỹ thuật thiết kế","Tự động hóa (lớp#phương thức)","Rủi ro","Trạng thái"]
out = os.path.join(os.path.dirname(__file__), "..", "docs", "test-cases"); os.makedirs(out, exist_ok=True)
ids = [t[0] for t in T]; assert len(ids) == len(set(ids)), "ID trùng"
with open(os.path.join(out, "test-cases.csv"), "w", newline="", encoding="utf-8-sig") as f:
    w = csv.writer(f); w.writerow(HDR)
    for t in T: w.writerow(list(t) + ["Chưa chạy"])
m = defaultdict(list)
for t in T: m[t[1]].append(t[0])
with open(os.path.join(out, "rtm.csv"), "w", newline="", encoding="utf-8-sig") as f:
    w = csv.writer(f); w.writerow(["Mã yêu cầu","Mô tả","Số TC","Danh sách Test Case","Đã phủ"])
    for r, d in REQS.items(): w.writerow([r, d, len(m[r]), "; ".join(m[r]), "Có" if m[r] else "KHÔNG"])
fr = [r for r in REQS if r.startswith("FR")]; cov = sum(1 for r in fr if m[r]) / len(fr) * 100
types = defaultdict(int)
for t in T: types[t[2]] += 1
auto = sum(1 for t in T if "#" in t[10])
with open(os.path.join(out, "coverage.md"), "w", encoding="utf-8") as f:
    f.write(f"# Thống kê test case (sinh tự động bởi tools/gen_testcases.py)\n\n- Tổng số test case: **{len(T)}** (yêu cầu tối thiểu 60)\n")
    f.write(f"- Độ bao phủ yêu cầu chức năng: **{cov:.0f}%** ({sum(1 for r in fr if m[r])}/{len(fr)}) (yêu cầu ≥ 80%)\n")
    f.write(f"- Test case đã gắn với test tự động: **{auto}**\n- Phân loại: " + ", ".join(f"{k}: {v}" for k, v in types.items()) + "\n")
    f.write("- Trạng thái thực thi: cập nhật cột 'Trạng thái' từ báo cáo JUnit/Playwright sau mỗi lần chạy thật.\n")
try:
    from openpyxl import Workbook
    wb = Workbook(); ws = wb.active; ws.title = "TestCases"; ws.append(HDR)
    for t in T: ws.append(list(t) + ["Chưa chạy"])
    ws2 = wb.create_sheet("RTM"); ws2.append(["Mã yêu cầu","Mô tả","Số TC","Danh sách Test Case","Đã phủ"])
    for r, d in REQS.items(): ws2.append([r, d, len(m[r]), "; ".join(m[r]), "Có" if m[r] else "KHÔNG"])
    wb.save(os.path.join(out, "test-cases.xlsx"))
except ImportError:
    pass
print(f"{len(T)} test case, phủ FR {cov:.0f}%, gắn tự động {auto}")
