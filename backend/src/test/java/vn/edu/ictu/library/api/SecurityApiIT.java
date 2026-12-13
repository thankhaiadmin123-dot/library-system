package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.restassured.http.ContentType;

import java.util.Map;

import org.junit.jupiter.api.Test;

class SecurityApiIT extends AbstractApiIT {
    @Test
void crossSiteForm_cookieTokenWithoutAuthorization_returns401() {

    String token = member1();

    given()
        .header(
            "Origin",
            "https://example.invalid"
        )
        .cookie("lib_token", token)
        .contentType(ContentType.URLENC)
        .formParam("bookId", "1")
        .post("/api/loans")
        .then()
        .statusCode(401);
}
    @Test
    void login_sqlInjection_returns401() {

        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "username", "admin' --",
                "password", "' OR '1'='1"
            ))
            .post("/api/auth/login")
            .then()
            .statusCode(401);
    }

    @Test
    void tamperedToken_returns401() {

        String token = member1();

        given()
            .header(
                "Authorization",
                "Bearer " + token + "x"
            )
            .get("/api/books")
            .then()
            .statusCode(401);
    }

    @Test
    void responses_includeSecurityHeaders() {

        auth(member1())
            .get("/api/books")
            .then()
            .statusCode(200)

            .header(
                "X-Content-Type-Options",
                "nosniff"
            )

            .header(
                "X-Frame-Options",
                "DENY"
            )

            .header(
                "Content-Security-Policy",
                containsString("base-uri 'none'")
            )

            .header(
                "Permissions-Policy",
                containsString("camera=()")
            )

            .header(
                "Cross-Origin-Opener-Policy",
                "same-origin"
            )

            .header(
                "Cross-Origin-Embedder-Policy",
                "require-corp"
            )

            .header(
                "Cross-Origin-Resource-Policy",
                "same-origin"
            )

            .header(
                "Cache-Control",
                containsString("no-cache")
            );
    }

    @Test
    void xssPayload_storedAsData() {

        String payload = "<script>alert(1)</script>";

        int id = createBook(
            payload,
            "XSS",
            1
        );

        auth(member1())
            .get("/api/books/" + id)
            .then()
            .statusCode(200)
            .contentType(
                containsString("application/json")
            )
            .body(
                "title",
                equalTo(payload)
            );
    }

    @Test
    void member_adminEndpoints_return403() {

        String token = member1();

        auth(token)
            .get("/api/users")
            .then()
            .statusCode(403);

        auth(token)
            .body(Map.of("role", "ADMIN"))
            .put("/api/users/1/role")
            .then()
            .statusCode(403);

        auth(token)
            .body(Map.of("active", false))
            .put("/api/users/1/active")
            .then()
            .statusCode(403);
    }

    @Test
    void lockedUser_existingToken_returns401() {

        String name = registerUser();

        String token = login(
            name,
            "Pass@123"
        );

        int id = auth(token)
            .get("/api/users/me")
            .then()
            .statusCode(200)
            .extract()
            .path("id");

        auth(admin())
            .body(Map.of("active", false))
            .put("/api/users/" + id + "/active")
            .then()
            .statusCode(200);

        auth(token)
            .get("/api/books")
            .then()
            .statusCode(401);
    }

    @Test
    void me_doesNotExposePassword() {

        auth(member1())
            .get("/api/users/me")
            .then()
            .statusCode(200)
            .body(
                "username",
                equalTo("member1")
            )
            .body(
                "$",
                not(hasKey("password"))
            );
    }
}