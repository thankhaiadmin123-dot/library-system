package vn.edu.ictu.library.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;

class LoanApiIT extends AbstractApiIT {

    private int available(int bookId) {
        return auth(member1()).get("/api/books/" + bookId).then().extract().path("availableCopies");
    }

    @Test
    void borrow_available_returns201() {
        int book = createBook("Mượn được " + uid(), "L", 2);
        auth(newMemberToken()).body(Map.of("bookId", book)).post("/api/loans").then().statusCode(201)
                .body("status", equalTo("BORROWED")).body("dueDate", notNullValue()).body("fine", equalTo(0));
        org.junit.jupiter.api.Assertions.assertEquals(1, available(book));
    }

    @Test
    void borrow_unknownBook_returns404() {
        auth(newMemberToken()).body(Map.of("bookId", 999999999)).post("/api/loans").then().statusCode(404);
    }

    @Test
    void borrow_noCopies_returns409() {
        int book = createBook("Hết sách " + uid(), "L", 1);
        borrow(newMemberToken(), book);
        auth(newMemberToken()).body(Map.of("bookId", book)).post("/api/loans").then().statusCode(409);
    }

    @Test
    void borrow_sameBookTwice_returns409() {
        int book = createBook("Mượn hai lần " + uid(), "L", 3);
        String t = newMemberToken();
        borrow(t, book);
        auth(t).body(Map.of("bookId", book)).post("/api/loans").then().statusCode(409);
    }

    @Test
    void borrow_sixthBook_returns409() {
        String t = newMemberToken();
        for (int i = 0; i < 5; i++) borrow(t, createBook("Giới hạn " + i + " " + uid(), "L", 1));
        int sixth = createBook("Cuốn thứ sáu " + uid(), "L", 1);
        auth(t).body(Map.of("bookId", sixth)).post("/api/loans").then().statusCode(409);
        org.junit.jupiter.api.Assertions.assertEquals(1, available(sixth));
    }

    @Test
    void borrow_withoutToken_returns401() {
        given().contentType("application/json").body(Map.of("bookId", 1)).post("/api/loans").then().statusCode(401);
    }

    @Test
    void return_ownLoan_restoresCopy() {
        int book = createBook("Trả sách " + uid(), "L", 2);
        String t = newMemberToken();
        int loan = borrow(t, book);
        auth(t).post("/api/loans/" + loan + "/return").then().statusCode(200)
                .body("status", equalTo("RETURNED")).body("returnDate", notNullValue()).body("fine", equalTo(0));
        org.junit.jupiter.api.Assertions.assertEquals(2, available(book));
    }

    @Test
    void return_twice_returns409() {
        String t = newMemberToken();
        int loan = borrow(t, createBook("Trả hai lần " + uid(), "L", 2));
        auth(t).post("/api/loans/" + loan + "/return").then().statusCode(200);
        auth(t).post("/api/loans/" + loan + "/return").then().statusCode(409);
    }

    @Test
    void return_otherMembersLoan_returns403() {
        int loan = borrow(newMemberToken(), createBook("IDOR trả " + uid(), "L", 2));
        auth(newMemberToken()).post("/api/loans/" + loan + "/return").then().statusCode(403);
    }

    @Test
    void getLoan_otherMember_returns403() {
        int loan = borrow(newMemberToken(), createBook("IDOR xem " + uid(), "L", 2));
        auth(newMemberToken()).get("/api/loans/" + loan).then().statusCode(403);
    }

    @Test
    void myLoans_returnsOnlyOwn() {
        String name = registerUser();
        String t = login(name, "Pass@123");
        borrow(t, createBook("Của tôi " + uid(), "L", 2));
        borrow(newMemberToken(), createBook("Của người khác " + uid(), "L", 2));
        auth(t).get("/api/loans/my").then().statusCode(200)
                .body("size()", equalTo(1)).body("[0].username", equalTo(name));
    }

    @Test
    void allLoans_asMember_returns403() {
        auth(member1()).get("/api/loans").then().statusCode(403);
    }

    @Test
    void allLoans_asLibrarian_returns200() {
        borrow(newMemberToken(), createBook("Cho thủ thư " + uid(), "L", 1));
        auth(librarian()).get("/api/loans").then().statusCode(200).body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    void return_byLibrarian_returns200() {
        int loan = borrow(newMemberToken(), createBook("Thủ thư trả hộ " + uid(), "L", 1));
        auth(librarian()).post("/api/loans/" + loan + "/return").then().statusCode(200)
                .body("status", equalTo("RETURNED"));
    }

    /** Tranh chấp: 10 người cùng mượn sách chỉ còn 3 bản -> đúng 3 thành công, không bán lố. */
    @Test
    void borrow_concurrent_neverOversells() throws Exception {
        int copies = 3, users = 10;
        int book = createBook("Tranh chấp " + uid(), "L", copies);
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < users; i++) tokens.add(newMemberToken());

        ExecutorService pool = Executors.newFixedThreadPool(users);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (String t : tokens) {
            results.add(pool.submit(() -> {
                start.await();
                return auth(t).body(Map.of("bookId", book)).post("/api/loans").statusCode();
            }));
        }
        start.countDown();
        int ok = 0, conflict = 0;
        for (Future<Integer> f : results) {
            int code = f.get(60, TimeUnit.SECONDS);
            if (code == 201) ok++;
            else if (code == 409) conflict++;
        }
        pool.shutdown();
        org.junit.jupiter.api.Assertions.assertEquals(copies, ok, "Số lượt mượn thành công phải bằng số bản");
        org.junit.jupiter.api.Assertions.assertEquals(users - copies, conflict);
        org.junit.jupiter.api.Assertions.assertEquals(0, available(book));
    }
}
