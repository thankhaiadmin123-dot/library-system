package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Kiểm tra thông báo lỗi nhập liệu bằng tiếng Việt cho từng trường và từng loại ràng buộc. */
class ValidationMessageApiIT extends AbstractApiIT {

    private void register(String username, String password, String fullName, String email, String expected) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("fullName", fullName);
        body.put("email", email);
        given().contentType(ContentType.JSON).body(body).post("/api/auth/register")
                .then().statusCode(400).body("message", equalTo(expected));
    }

    private void createBook(Map<String, Object> body, String expected) {
        auth(librarian()).body(body).post("/api/books").then().statusCode(400).body("message", equalTo(expected));
    }

    @Test
    void register_invalidEmail_message() {
        register("u" + uid(), "Pass@123", "Người dùng", "khong-phai-email", "Email không đúng định dạng");
    }

    @Test
    void register_usernameTooShort_message() {
        register("ab", "Pass@123", "Người dùng", "a" + uid() + "@test.vn", "Tên đăng nhập có độ dài không hợp lệ");
    }

    @Test
    void register_usernameWithSpace_message() {
        register("ab cd", "Pass@123", "Người dùng", "a" + uid() + "@test.vn", "Tên đăng nhập chứa ký tự không hợp lệ");
    }

    @Test
    void register_passwordTooShort_message() {
        register("u" + uid(), "12345", "Người dùng", "a" + uid() + "@test.vn", "Mật khẩu có độ dài không hợp lệ");
    }

    @Test
    void register_blankFullName_message() {
        register("u" + uid(), "Pass@123", "", "a" + uid() + "@test.vn", "Họ và tên không được để trống");
    }

    @Test
    void createBook_blankIsbn_message() {
        Map<String, Object> b = bookBody("Sách " + uid(), "VAL", 1);
        b.put("isbn", "");
        createBook(b, "ISBN không được để trống");
    }

    @Test
    void createBook_blankTitle_message() {
        createBook(bookBody("", "VAL", 1), "Tên sách không được để trống");
    }

    @Test
    void createBook_blankCategory_message() {
        createBook(bookBody("Sách " + uid(), "", 1), "Thể loại không được để trống");
    }

    @Test
    void createBook_zeroCopies_message() {
        createBook(bookBody("Sách " + uid(), "VAL", 0), "Số bản nhỏ hơn mức cho phép");
    }

    @Test
    void createBook_tooManyCopies_message() {
        createBook(bookBody("Sách " + uid(), "VAL", 100001), "Số bản lớn hơn mức cho phép");
    }

    @Test
    void createBook_descriptionTooLong_message() {
        Map<String, Object> b = bookBody("Sách " + uid(), "VAL", 1);
        b.put("description", "x".repeat(2001));
        createBook(b, "Cốt truyện có độ dài không hợp lệ");
    }

    @Test
    void borrow_missingBookId_message() {
        auth(member1()).body(Map.of()).post("/api/loans").then().statusCode(400)
                .body("message", equalTo("Mã sách không được để trống"));
    }

    @Test
    void changeRole_missingRole_message() {
        auth(admin()).body(Map.of()).put("/api/users/999999/role").then().statusCode(400)
                .body("message", equalTo("Quyền không được để trống"));
    }

    @Test
    void lock_missingActive_message() {
        auth(admin()).body(Map.of()).put("/api/users/999999/active").then().statusCode(400)
                .body("message", equalTo("Trạng thái không được để trống"));
    }
}