package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import org.junit.jupiter.api.Test;

class BookApiIT extends AbstractApiIT {

    @Test
    void search_withoutToken_returns401() {
        given().get("/api/books").then().statusCode(401);
    }

    @Test
    void search_byKeyword_returnsOnlyMatches() {
        String key = "Zeta" + uid();
        createBook(key + " Handbook", "KW" + uid(), 1);
        createBook("Khác hẳn " + uid(), "KW" + uid(), 1);
        auth(member1()).queryParam("keyword", key).get("/api/books").then().statusCode(200)
                .body("totalElements", equalTo(1)).body("content[0].title", containsString(key));
    }

    @Test
    void search_byCategory_filtersResults() {
        String cat = "CAT" + uid();
        createBook("Sách A " + uid(), cat, 1);
        createBook("Sách B " + uid(), cat, 1);
        createBook("Sách C " + uid(), "OTHER" + uid(), 1);
        auth(member1()).queryParam("category", cat).get("/api/books").then().statusCode(200)
                .body("totalElements", equalTo(2));
    }

    @Test
    void search_pagination_splitsPages() {
        String cat = "PG" + uid();
        for (int i = 0; i < 3; i++) createBook("Trang " + i + " " + uid(), cat, 1);
        auth(member1()).queryParams("category", cat, "size", 2, "page", 0).get("/api/books").then().statusCode(200)
                .body("content.size()", equalTo(2)).body("totalPages", equalTo(2)).body("totalElements", equalTo(3));
        auth(member1()).queryParams("category", cat, "size", 2, "page", 1).get("/api/books").then().statusCode(200)
                .body("content.size()", equalTo(1));
    }

    @Test
    void search_sqlInjectionKeyword_returnsEmpty() {
        auth(member1()).queryParam("keyword", "' OR '1'='1' --").get("/api/books").then().statusCode(200)
                .body("totalElements", equalTo(0));
    }

    @Test
    void getById_existing_returns200() {
        int id = createBook("Chi tiết " + uid(), "DT", 2);
        auth(member1()).get("/api/books/" + id).then().statusCode(200)
                .body("id", equalTo(id)).body("availableCopies", equalTo(2));
    }

    @Test
    void getById_missing_returns404() {
        auth(member1()).get("/api/books/999999999").then().statusCode(404);
    }

    @Test
    void create_asMember_returns403() {
        auth(member1()).body(bookBody("Không được tạo", "X", 1)).post("/api/books").then().statusCode(403);
    }

    @Test
    void create_asLibrarian_returns201() {
        auth(librarian()).body(bookBody("Sách mới " + uid(), "X", 3)).post("/api/books").then().statusCode(201)
                .body("availableCopies", equalTo(3)).body("totalCopies", equalTo(3));
    }

    @Test
    void create_duplicateIsbn_returns409() {
        Map<String, Object> body = bookBody("Trùng ISBN " + uid(), "X", 1);
        String lib = librarian();
        auth(lib).body(body).post("/api/books").then().statusCode(201);
        auth(lib).body(body).post("/api/books").then().statusCode(409);
    }

    @Test
    void create_zeroCopies_returns400() {
        auth(librarian()).body(bookBody("Biên 0 bản", "X", 0)).post("/api/books").then().statusCode(400);
    }

    @Test
    void create_missingTitle_returns400() {
        Map<String, Object> body = bookBody("", "X", 1);
        auth(librarian()).body(body).post("/api/books").then().statusCode(400);
    }

    @Test
    void update_validData_returns200() {
        int id = createBook("Cũ " + uid(), "X", 2);
        Map<String, Object> body = bookBody("Mới " + uid(), "Y", 5);
        auth(librarian()).body(body).put("/api/books/" + id).then().statusCode(200)
                .body("totalCopies", equalTo(5)).body("availableCopies", equalTo(5)).body("category", equalTo("Y"));
    }

    @Test
    void delete_withoutLoans_returns204() {
        int id = createBook("Xóa " + uid(), "X", 1);
        String lib = librarian();
        auth(lib).delete("/api/books/" + id).then().statusCode(204);
        auth(lib).get("/api/books/" + id).then().statusCode(404);
    }

    @Test
    void delete_withActiveLoan_returns409() {
        int id = createBook("Đang mượn " + uid(), "X", 2);
        borrow(newMemberToken(), id);
        auth(librarian()).delete("/api/books/" + id).then().statusCode(409);
    }
}
