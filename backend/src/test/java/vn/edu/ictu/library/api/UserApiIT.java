package vn.edu.ictu.library.api;

import static org.hamcrest.Matchers.*;

import java.util.Map;
import org.junit.jupiter.api.Test;

class UserApiIT extends AbstractApiIT {

    private int idOf(String token) {
        return auth(token).get("/api/users/me").then().extract().path("id");
    }

    @Test
    void list_asMember_returns403() {
        auth(member1()).get("/api/users").then().statusCode(403);
    }

    @Test
    void list_asAdmin_returns200() {
        auth(admin()).get("/api/users").then().statusCode(200).body("size()", greaterThanOrEqualTo(4));
    }

    @Test
    void me_returnsProfile() {
        auth(member1()).get("/api/users/me").then().statusCode(200)
                .body("username", equalTo("member1")).body("role", equalTo("MEMBER")).body("active", equalTo(true));
    }

    @Test
    void changeRole_valid_returns200() {
        int id = idOf(newMemberToken());
        auth(admin()).body(Map.of("role", "LIBRARIAN")).put("/api/users/" + id + "/role").then().statusCode(200)
                .body("role", equalTo("LIBRARIAN"));
    }

    @Test
    void changeRole_self_returns400() {
        String t = admin();
        auth(t).body(Map.of("role", "MEMBER")).put("/api/users/" + idOf(t) + "/role").then().statusCode(400);
    }

    @Test
    void changeRole_invalidValue_returns400() {
        int id = idOf(newMemberToken());
        auth(admin()).body(Map.of("role", "SUPERMAN")).put("/api/users/" + id + "/role").then().statusCode(400);
    }

    @Test
    void lock_user_blocksLogin() {
        String name = registerUser();
        int id = idOf(login(name, "Pass@123"));
        auth(admin()).body(Map.of("active", false)).put("/api/users/" + id + "/active").then().statusCode(200);
        io.restassured.RestAssured.given().contentType("application/json")
                .body(Map.of("username", name, "password", "Pass@123")).post("/api/auth/login").then().statusCode(403);
    }

    @Test
    void lock_unknownUser_returns404() {
        auth(admin()).body(Map.of("active", false)).put("/api/users/999999999/active").then().statusCode(404);
    }
}
