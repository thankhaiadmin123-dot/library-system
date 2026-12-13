package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import io.restassured.response.ValidatableResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class CoverApiIT extends AbstractApiIT {
    // Ảnh PNG 1x1 hợp lệ
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

    private ValidatableResponse upload(String token, int bookId, byte[] bytes, String type) {
        return given().header("Authorization", "Bearer " + token)
                .multiPart("file", "cover", bytes, type)
                .post("/api/books/" + bookId + "/cover").then();
    }

    @Test
    void upload_asLibrarian_thenAnyoneCanViewImage() {
        int id = createBook("Bìa " + uid(), "COV", 1);
        upload(librarian(), id, PNG, "image/png").statusCode(200).body("hasCover", equalTo(true));
        byte[] got = given().get("/api/books/" + id + "/cover").then().statusCode(200)
                .contentType("image/png").extract().asByteArray();
        assertArrayEquals(PNG, got);
    }

    @Test
    void upload_asMember_returns403() {
        int id = createBook("Bìa member " + uid(), "COV", 1);
        upload(member1(), id, PNG, "image/png").statusCode(403);
    }

    @Test
    void upload_fakeImageContent_returns400() {
        int id = createBook("Bìa giả " + uid(), "COV", 1);
        upload(librarian(), id, "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8), "image/png").statusCode(400);
    }

    @Test
    void upload_svg_returns400() {
        int id = createBook("Bìa svg " + uid(), "COV", 1);
        upload(librarian(), id, "<svg xmlns='http://www.w3.org/2000/svg'/>".getBytes(StandardCharsets.UTF_8),
                "image/svg+xml").statusCode(400);
    }

    @Test
    void cover_missingThenDeleted_returns404() {
        int id = createBook("Bìa xóa " + uid(), "COV", 1);
        given().get("/api/books/" + id + "/cover").then().statusCode(404);
        String lib = librarian();
        upload(lib, id, PNG, "image/png").statusCode(200);
        auth(lib).delete("/api/books/" + id + "/cover").then().statusCode(200).body("hasCover", equalTo(false));
        given().get("/api/books/" + id + "/cover").then().statusCode(404);
    }
}