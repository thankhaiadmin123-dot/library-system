package vn.edu.ictu.library.service;

import java.time.LocalDate;
import vn.edu.ictu.library.entity.*;

/** Hàm dựng dữ liệu cho unit test (không dùng CSDL). */
final class TestData {
    private TestData() { }

    static User user(Long id, String username, Role role) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setPassword("hash");
        u.setFullName(username);
        u.setEmail(username + "@test.vn");
        u.setRole(role);
        return u;
    }

    static Book book(Long id, String title, int total, int available) {
        Book b = new Book();
        b.setId(id);
        b.setIsbn("ISBN-" + id);
        b.setTitle(title);
        b.setAuthor("Tác giả");
        b.setCategory("Test");
        b.setTotalCopies(total);
        b.setAvailableCopies(available);
        return b;
    }

    static Loan loan(Long id, User u, Book b, LocalDate borrow, LocalDate due, LoanStatus st) {
        Loan l = new Loan();
        l.setId(id);
        l.setUser(u);
        l.setBook(b);
        l.setBorrowDate(borrow);
        l.setDueDate(due);
        l.setStatus(st);
        return l;
    }
}
