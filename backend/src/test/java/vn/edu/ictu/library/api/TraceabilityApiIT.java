package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Bổ sung các assertion chưa đủ minh chứng trong ma trận RTM. */
class TraceabilityApiIT extends AbstractApiIT {

    private static final String INVALID_CREDENTIALS = "Sai tên đăng nhập hoặc mật khẩu";

    private static Map<String, Object> registration(String username) {
        return Map.of("username", username, "password", "Pass@123",
                "fullName", "Hội viên kiểm thử", "email", username + "@test.vn");
    }

    private static Response register(Map<String, Object> request) {
        return given().contentType(ContentType.JSON).body(request).post("/api/auth/register");
    }

    private static Response loginAttempt(String username, String password) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .post("/api/auth/login");
    }

    /** TC-AUTH-008: kể cả gửi role=ADMIN khi đăng ký, quyền vẫn là MEMBER. */
    @Test
    void registrationWithAdminRole_staysMember() {
        String username = "u" + uid();
        Map<String, Object> request = new java.util.HashMap<>(registration(username));
        request.put("role", "ADMIN");

        register(request).then().statusCode(201)
                .body("username", equalTo(username))
                .body("role", equalTo("MEMBER"));

        String token = loginAttempt(username, "Pass@123").then().statusCode(200)
                .body("role", equalTo("MEMBER")).extract().path("token");
        auth(token).get("/api/users").then().statusCode(403);
    }

    /** TC-AUTH-011: hai lỗi xác thực phải có cùng thông báo công khai. */
    @Test
    void unknownUserAndWrongPassword_haveSamePublicMessage() {
        loginAttempt("missing_" + uid(), "Pass@123").then().statusCode(401)
                .body("message", equalTo(INVALID_CREDENTIALS));
        loginAttempt("member1", "Wrong@123").then().statusCode(401)
                .body("message", equalTo(INVALID_CREDENTIALS));
    }

    /** TC-BOOK-010: kiểm tra dữ liệu và header trên cùng phản hồi chứa payload. */
    @Test
    void xssTitleResponse_isJsonWithSecurityHeaders() {
        String title = "<script>alert(1)</script>";
        int id = createBook(title, "XSS", 1);

        auth(member1()).get("/api/books/" + id).then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("title", equalTo(title))
                .header("X-Content-Type-Options", equalTo("nosniff"))
                .header("Content-Security-Policy", containsString("base-uri 'none'"));
    }

    private static void assertAvailable(String token, int bookId, int copies) {
        auth(token).get("/api/books/" + bookId).then().statusCode(200)
                .body("availableCopies", equalTo(copies));
    }

    /** TC-LOAN-014: trả lần hai không làm tăng tồn kho. */
    @Test
    void duplicateReturn_doesNotIncreaseStock() {
        String token = newMemberToken();
        int bookId = createBook("Trả hai lần " + uid(), "RTM", 2);
        int loanId = borrow(token, bookId);

        assertAvailable(token, bookId, 1);
        auth(token).post("/api/loans/" + loanId + "/return").then().statusCode(200);
        assertAvailable(token, bookId, 2);

        auth(token).post("/api/loans/" + loanId + "/return").then().statusCode(409);
        assertAvailable(token, bookId, 2);
    }

    private static void assertPublicError(Response response, int status, String message) {
        response.then().statusCode(status).contentType(ContentType.JSON)
                .body("status", equalTo(status))
                .body("message", equalTo(message))
                .body("timestamp", notNullValue())
                .body("$", aMapWithSize(3))
                .body("$", not(hasKey("stack")))
                .body("$", not(hasKey("trace")))
                .body("$", not(hasKey("exception")));
    }

    /** TC-USB-001: kiểm tra cấu trúc lỗi công khai ở cả 400, 404 và 409. */
    @Test
    void publicErrors_400_404_409_haveClearMessageAndNoStackTrace() {
        assertPublicError(
                given().contentType(ContentType.JSON)
                        .body(Map.of("username", "member1")).post("/api/auth/login"),
                400, "Mật khẩu không được để trống");

        assertPublicError(auth(member1()).get("/api/books/999999999"),
                404, "Không tìm thấy sách");

        String username = registerUser();
        assertPublicError(register(registration(username)),
                409, "Tên đăng nhập đã tồn tại");
    }
}
