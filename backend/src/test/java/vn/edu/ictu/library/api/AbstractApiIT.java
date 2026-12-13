package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/** Lớp cơ sở cho API test: chạy ứng dụng thật trên cổng ngẫu nhiên (H2 chế độ MySQL), dữ liệu test sinh ngẫu nhiên nên chạy lại được. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
abstract class AbstractApiIT {
    @LocalServerPort
    int port;

    @BeforeEach
    void setUpRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    static String uid() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    static String login(String username, String password) {
        return given().contentType(ContentType.JSON).body(Map.of("username", username, "password", password))
                .post("/api/auth/login").then().statusCode(200).extract().path("token");
    }

    static RequestSpecification auth(String token) {
        return given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON);
    }

    static String admin() { return login("admin", "Admin@123"); }
    static String librarian() { return login("librarian", "Lib@12345"); }
    static String member1() { return login("member1", "Member@123"); }
    static String member2() { return login("member2", "Member@123"); }

    /** Đăng ký hội viên mới, trả về username (mật khẩu luôn là Pass@123). */
    static String registerUser() {
        String name = "u" + uid();
        given().contentType(ContentType.JSON)
                .body(Map.of("username", name, "password", "Pass@123", "fullName", "Test " + name, "email", name + "@test.vn"))
                .post("/api/auth/register").then().statusCode(201);
        return name;
    }

    static String newMemberToken() {
        return login(registerUser(), "Pass@123");
    }

    static Map<String, Object> bookBody(String title, String category, int copies) {
        Map<String, Object> m = new HashMap<>();
        m.put("isbn", "ISBN-" + uid() + uid());
        m.put("title", title);
        m.put("author", "Tác giả kiểm thử");
        m.put("category", category);
        m.put("totalCopies", copies);
        return m;
    }

    /** Thủ thư tạo sách mới, trả về id. */
    static int createBook(String title, String category, int copies) {
        return auth(librarian()).body(bookBody(title, category, copies)).post("/api/books")
                .then().statusCode(201).extract().path("id");
    }

    static int borrow(String token, int bookId) {
        return auth(token).body(Map.of("bookId", bookId)).post("/api/loans").then().statusCode(201).extract().path("id");
    }
}
