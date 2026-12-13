package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ErrorHandlingApiIT extends AbstractApiIT {

    @Test
    void wrongHttpMethod_returns405() {

        given()
                .delete("/api/auth/login")
                .then()
                .statusCode(405)
                .body(
                        "message",
                        equalTo("Phương thức không được hỗ trợ")
                );
    }

    @Test
    void unknownPath_returns404() {

        auth(member1())
                .get("/api/khong-ton-tai-" + uid())
                .then()
                .statusCode(404)
                .body(
                        "message",
                        equalTo("Không tìm thấy tài nguyên")
                );
    }

    @Test
    void malformedJson_returns400() {

        given()
                .contentType(ContentType.JSON)
                .body("{ day khong phai json")
                .post("/api/auth/login")
                .then()
                .statusCode(400)
                .body(
                        "message",
                        equalTo("Dữ liệu yêu cầu không hợp lệ")
                );
    }

    @Test
    void blankAuthor_returnsVietnameseValidationMessage() {

        Map<String, Object> body = bookBody(
                "Thiếu tác giả " + uid(),
                "ERR",
                1
        );

        body.put("author", "");

        auth(librarian())
                .body(body)
                .post("/api/books")
                .then()
                .statusCode(400)
                .body(
                        "message",
                        equalTo("Tác giả không được để trống")
                );
    }

    @Test
    void coverUpload_missingFilePart_returns400() {

        int id = createBook(
                "Thiếu phần tệp " + uid(),
                "ERR",
                1
        );

        given()
                .header(
                        "Authorization",
                        "Bearer " + librarian()
                )
                .multiPart(
                        "khac",
                        "a.png",
                        new byte[]{1, 2, 3},
                        "image/png"
                )
                .post("/api/books/" + id + "/cover")
                .then()
                .statusCode(400);
    }

    // Regression test cho lỗi ZAP phát hiện.
    @Test
    void coverUpload_malformedMultipart_returns400()
            throws Exception {

        int id = createBook(
                "Multipart lỗi " + uid(),
                "ERR",
                1
        );

        String boundary = "LibraryTestBoundary";

        String body = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; "
                + "name=\"file\"; filename=\"cover.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n"
                + "incomplete file";

        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(
                                "http://localhost:" + port
                                        + "/api/books/"
                                        + id
                                        + "/cover"
                        )
                )
                .header(
                        "Authorization",
                        "Bearer " + librarian()
                )
                .header(
                        "Content-Type",
                        "multipart/form-data; boundary="
                                + boundary
                )
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request,
                        HttpResponse.BodyHandlers.ofString(
                                StandardCharsets.UTF_8
                        )
                );

        assertEquals(400, response.statusCode());

        assertEquals(
                "Yêu cầu tải tệp không hợp lệ",
                JsonPath.from(response.body())
                        .getString("message")
        );
    }

    @Test
    void coverUpload_over2MB_returns413() {

        int id = createBook(
                "Ảnh quá lớn " + uid(),
                "ERR",
                1
        );

        given()
                .header(
                        "Authorization",
                        "Bearer " + librarian()
                )
                .multiPart(
                        "file",
                        "big.png",
                        new byte[2_500_000],
                        "image/png"
                )
                .post("/api/books/" + id + "/cover")
                .then()
                .statusCode(413);
    }
}