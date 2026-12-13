package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ManagementApiIT extends AbstractApiIT {

    // 1. Admin được xem phiếu mượn của hội viên
    @Test
    void allLoans_adminSeesNewMemberLoan() {
        String name = registerUser();

        String token = login(
                name, "Pass@123"
        );

        String title = "Dashboard " + uid();

        int bookId = createBook(
                title, "Management", 2
        );

        int loanId = borrow(token, bookId);

        String row =
                "find { it.id == " + loanId + " }";

        auth(admin())
                .get("/api/loans")
                .then()
                .statusCode(200)
                .body("id", hasItem(loanId))
                .body(
                        row + ".username",
                        equalTo(name)
                )
                .body(
                        row + ".bookId",
                        equalTo(bookId)
                )
                .body(
                        row + ".bookTitle",
                        equalTo(title)
                )
                .body(
                        row + ".status",
                        equalTo("BORROWED")
                )
                .body(
                        row + ".borrowDate",
                        notNullValue()
                )
                .body(
                        row + ".dueDate",
                        notNullValue()
                )
                .body(
                        row + ".fine",
                        equalTo(0)
                );
    }

    // 2. Kiểm tra lọc phiếu mượn theo trạng thái
    @Test
    void allLoans_filterByStatus_returnsCorrectRows() {
        String member = newMemberToken();

        int active = borrow(
                member,
                createBook(
                        "Active " + uid(),
                        "Management",
                        2
                )
        );

        int returned = borrow(
                member,
                createBook(
                        "Returned " + uid(),
                        "Management",
                        2
                )
        );

        auth(member)
                .post("/api/loans/" + returned + "/return")
                .then()
                .statusCode(200);

        String staff = librarian();

        auth(staff)
                .queryParam("status", "BORROWED")
                .get("/api/loans")
                .then()
                .statusCode(200)
                .body("id", hasItem(active))
                .body("id", not(hasItem(returned)))
                .body(
                        "status",
                        everyItem(equalTo("BORROWED"))
                );

        auth(staff)
                .queryParam("status", "RETURNED")
                .get("/api/loans")
                .then()
                .statusCode(200)
                .body("id", hasItem(returned))
                .body("id", not(hasItem(active)))
                .body(
                        "status",
                        everyItem(equalTo("RETURNED"))
                );
    }

    // 3. Trạng thái không hợp lệ phải trả lỗi 400
    @Test
    void allLoans_invalidStatus_returns400() {
        auth(admin())
                .queryParam("status", "INVALID")
                .get("/api/loans")
                .then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", notNullValue());
    }

    // 4. Không có JWT phải trả lỗi 401
    @Test
    void allLoans_withoutToken_returns401() {
        given()
                .get("/api/loans")
                .then()
                .statusCode(401);
    }

    // 5. Thủ thư không được xem danh sách tài khoản
    @Test
    void users_librarianCannotReadFullUserList() {
        auth(librarian())
                .get("/api/users")
                .then()
                .statusCode(403);
    }

    // 6. Cập nhật số lượng sách đang được mượn
    @Test
    void updateBook_preservesBorrowedCopiesAndPersistsChanges() {
        String staff = librarian();

        int bookId = createBook(
                "Old " + uid(),
                "Management",
                3
        );

        borrow(newMemberToken(), bookId);
        borrow(newMemberToken(), bookId);

        String originalIsbn = auth(staff)
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .extract()
                .path("isbn");

        Map<String, Object> body = bookBody(
                "New " + uid(),
                "Updated",
                1
        );

        body.put("isbn", originalIsbn);

        body.put(
                "description",
                "  Updated description  "
        );

        // Có 2 bản đang mượn.
        // Giảm tổng số bản xuống 1 phải bị từ chối.
        auth(staff)
                .body(body)
                .put("/api/books/" + bookId)
                .then()
                .statusCode(400);

        // Kiểm tra dữ liệu không bị thay đổi
        auth(staff)
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .body(
                        "totalCopies",
                        equalTo(3)
                )
                .body(
                        "availableCopies",
                        equalTo(1)
                );

        // Tăng tổng số bản lên 5
        body.put("totalCopies", 5);

        auth(staff)
                .body(body)
                .put("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .body(
                        "totalCopies",
                        equalTo(5)
                )
                .body(
                        "availableCopies",
                        equalTo(3)
                );

        // Kiểm tra dữ liệu được lưu thực tế
        auth(member1())
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .body(
                        "isbn",
                        equalTo(originalIsbn)
                )
                .body(
                        "title",
                        equalTo(body.get("title"))
                )
                .body(
                        "category",
                        equalTo("Updated")
                )
                .body(
                        "description",
                        equalTo("Updated description")
                )
                .body(
                        "totalCopies",
                        equalTo(5)
                )
                .body(
                        "availableCopies",
                        equalTo(3)
                );
    }

    // 7. Hội viên không có quyền chỉnh sửa sách
    @Test
    void updateBook_asMember_returns403() {
        int bookId = createBook(
                "Protected " + uid(),
                "Management",
                2
        );

        auth(newMemberToken())
                .body(bookBody(
                        "Unauthorized",
                        "Management",
                        4
                ))
                .put("/api/books/" + bookId)
                .then()
                .statusCode(403);

        auth(member1())
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .body(
                        "title",
                        startsWith("Protected ")
                )
                .body(
                        "totalCopies",
                        equalTo(2)
                );
    }

    // 8. Admin trả sách và chỉ hoàn số lượng một lần
    @Test
    void returnLoan_adminUpdatesStatusAndRestoresStockOnlyOnce() {
        String member = newMemberToken();

        int bookId = createBook(
                "Admin return " + uid(),
                "Management",
                1
        );

        int loanId = borrow(member, bookId);

        String staff = admin();

        auth(staff)
                .post("/api/loans/" + loanId + "/return")
                .then()
                .statusCode(200)
                .body(
                        "status",
                        equalTo("RETURNED")
                )
                .body(
                        "returnDate",
                        notNullValue()
                )
                .body("fine", equalTo(0));

        // Không cho xác nhận trả lần thứ hai
        auth(staff)
                .post("/api/loans/" + loanId + "/return")
                .then()
                .statusCode(409);

        // Kiểm tra trạng thái phiếu của hội viên
        auth(member)
                .get("/api/loans/" + loanId)
                .then()
                .statusCode(200)
                .body(
                        "status",
                        equalTo("RETURNED")
                )
                .body(
                        "bookId",
                        equalTo(bookId)
                );

        // Kiểm tra số bản còn lại
        auth(staff)
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200)
                .body(
                        "availableCopies",
                        equalTo(1)
                );
    }

    // 9. Không xóa sách đã có lịch sử mượn trả
    @Test
    void deleteBook_withReturnedHistory_returns409() {
        String member = newMemberToken();

        int bookId = createBook(
                "History " + uid(),
                "Management",
                1
        );

        int loanId = borrow(member, bookId);

        auth(member)
                .post("/api/loans/" + loanId + "/return")
                .then()
                .statusCode(200);

        auth(admin())
                .delete("/api/books/" + bookId)
                .then()
                .statusCode(409);

        // Lịch sử phiếu mượn phải được bảo toàn
        auth(member)
                .get("/api/loans/" + loanId)
                .then()
                .statusCode(200)
                .body(
                        "bookId",
                        equalTo(bookId)
                )
                .body(
                        "status",
                        equalTo("RETURNED")
                );

        // Sách vẫn phải tồn tại
        auth(member)
                .get("/api/books/" + bookId)
                .then()
                .statusCode(200);
    }
}