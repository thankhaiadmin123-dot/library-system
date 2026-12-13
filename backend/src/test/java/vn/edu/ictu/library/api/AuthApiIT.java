package vn.edu.ictu.library.api;

import static org.hamcrest.Matchers.*;

import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class AuthApiIT extends AbstractApiIT {

    private Map<String, Object> reg(String username, String password, String email) {
        return Map.of("username", username, "password", password, "fullName", "Người dùng", "email", email);
    }

    private io.restassured.response.ValidatableResponse register(Map<String, Object> body) {
        return given().contentType(ContentType.JSON).body(body).post("/api/auth/register").then();
    }

    @Test
    void register_validData_returns201() {
        String u = "u" + uid();
        register(reg(u, "Pass@123", u + "@test.vn")).statusCode(201)
                .body("username", equalTo(u)).body("role", equalTo("MEMBER")).body("$", not(hasKey("password")));
    }

    @Test
    void register_duplicateUsername_returns409() {
        String u = registerUser();
        register(reg(u, "Pass@123", "other" + uid() + "@test.vn")).statusCode(409);
    }

    @Test
    void register_duplicateEmail_returns409() {
        String u = "u" + uid();
        register(reg(u, "Pass@123", u + "@test.vn")).statusCode(201);
        register(reg("v" + uid(), "Pass@123", u + "@test.vn")).statusCode(409);
    }

    @Test
    void register_invalidEmail_returns400() {
        register(reg("u" + uid(), "Pass@123", "khong-phai-email")).statusCode(400);
    }

    @Test
    void register_passwordLength5_returns400() {
        String u = "u" + uid();
        register(reg(u, "12345", u + "@test.vn")).statusCode(400);
    }

    @Test
    void register_passwordLength6_returns201() {
        String u = "u" + uid();
        register(reg(u, "123456", u + "@test.vn")).statusCode(201);
    }

    @Test
    void register_usernameTooShort_returns400() {
        register(reg("ab", "Pass@123", "ab" + uid() + "@test.vn")).statusCode(400);
    }

    @Test
    void login_validCredentials_returnsToken() {
        given().contentType(ContentType.JSON).body(Map.of("username", "member1", "password", "Member@123"))
                .post("/api/auth/login").then().statusCode(200)
                .body("token", not(emptyString())).body("role", equalTo("MEMBER"));
    }

    @Test
    void login_wrongPassword_returns401() {
        given().contentType(ContentType.JSON).body(Map.of("username", "member1", "password", "sai-mat-khau"))
                .post("/api/auth/login").then().statusCode(401);
    }

    @Test
    void login_unknownUser_returns401() {
        given().contentType(ContentType.JSON).body(Map.of("username", "khong_ton_tai_" + uid(), "password", "x"))
                .post("/api/auth/login").then().statusCode(401);
    }

    @Test
    void login_missingFields_returns400() {
        given().contentType(ContentType.JSON).body(Map.of("username", "member1"))
                .post("/api/auth/login").then().statusCode(400);
    }
}
