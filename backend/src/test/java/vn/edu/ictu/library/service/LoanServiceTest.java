package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import vn.edu.ictu.library.dto.Dtos.LoanDto;
import vn.edu.ictu.library.entity.*;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.BookRepository;
import vn.edu.ictu.library.repository.LoanRepository;
import vn.edu.ictu.library.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    @Mock LoanRepository loans;
    @Mock BookRepository books;
    @Mock UserRepository users;

    final LocalDate today = LocalDate.of(2026, 12, 1);
    LoanService service;
    User member;
    Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC);
        service = new LoanService(loans, books, users, clock);
        member = user(1L, "member1", Role.MEMBER);
        book = book(10L, "Clean Code", 3, 3);
    }

    private void stubBorrowLookup() {
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        when(books.findByIdForUpdate(10L)).thenReturn(Optional.of(book));
    }

    private ApiException assertApi(HttpStatus status, org.junit.jupiter.api.function.Executable e) {
        ApiException ex = assertThrows(ApiException.class, e);
        assertEquals(status, ex.getStatus());
        return ex;
    }

    @Test
    void borrow_success_decrementsStock() {
        stubBorrowLookup();
        when(loans.save(any(Loan.class))).thenAnswer(i -> {
            Loan l = i.getArgument(0);
            l.setId(100L);
            return l;
        });
        LoanDto dto = service.borrow("member1", 10L);
        assertEquals(2, book.getAvailableCopies());
        assertEquals(today.plusDays(14), dto.dueDate());
        assertEquals(LoanStatus.BORROWED, dto.status());
        assertEquals("member1", dto.username());
    }

    @Test
    void borrow_bookNotFound_throws404() {
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        when(books.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        assertApi(HttpStatus.NOT_FOUND, () -> service.borrow("member1", 99L));
    }

    @Test
    void borrow_userNotFound_throws401() {
        when(users.findByUsername("ghost")).thenReturn(Optional.empty());
        assertApi(HttpStatus.UNAUTHORIZED, () -> service.borrow("ghost", 10L));
    }

    @Test
    void borrow_noCopies_throws409() {
        book.setAvailableCopies(0);
        stubBorrowLookup();
        assertApi(HttpStatus.CONFLICT, () -> service.borrow("member1", 10L));
        verify(loans, never()).save(any());
    }

    @Test
    void borrow_limitReached_throws409() {
        stubBorrowLookup();
        when(loans.countByUserAndStatus(member, LoanStatus.BORROWED)).thenReturn(5L);
        assertApi(HttpStatus.CONFLICT, () -> service.borrow("member1", 10L));
        assertEquals(3, book.getAvailableCopies());
    }

    @Test
    void borrow_duplicate_throws409() {
        stubBorrowLookup();
        when(loans.existsByUserAndBookAndStatus(member, book, LoanStatus.BORROWED)).thenReturn(true);
        assertApi(HttpStatus.CONFLICT, () -> service.borrow("member1", 10L));
    }

    // Tu day: ham giveBack khoa phieu bang findByIdForUpdate (chong hai request cung tra mot phieu)

    @Test
    void return_onTime_noFine() {
        Loan l = loan(100L, member, book, today.minusDays(5), today.plusDays(9), LoanStatus.BORROWED);
        book.setAvailableCopies(2);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        when(books.findByIdForUpdate(10L)).thenReturn(Optional.of(book));
        LoanDto dto = service.giveBack("member1", 100L);
        assertEquals(LoanStatus.RETURNED, dto.status());
        assertEquals(0, dto.fine());
        assertEquals(3, book.getAvailableCopies());
        assertEquals(today, dto.returnDate());
    }

    @Test
    void return_overdue_calculatesFine() {
        Loan l = loan(100L, member, book, today.minusDays(20), today.minusDays(3), LoanStatus.BORROWED);
        book.setAvailableCopies(2);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        when(books.findByIdForUpdate(10L)).thenReturn(Optional.of(book));
        assertEquals(3 * LoanService.FINE_PER_DAY, service.giveBack("member1", 100L).fine());
    }

    @Test
    void fine_boundaryOneDayLate_is5000() {
        assertEquals(5000L, LoanService.calcFine(today.minusDays(1), today));
    }

    @Test
    void fine_dueToday_isZero() {
        assertEquals(0L, LoanService.calcFine(today, today));
    }

    @Test
    void return_otherMember_throws403() {
        User other = user(2L, "member2", Role.MEMBER);
        Loan l = loan(100L, member, book, today, today.plusDays(14), LoanStatus.BORROWED);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member2")).thenReturn(Optional.of(other));
        assertApi(HttpStatus.FORBIDDEN, () -> service.giveBack("member2", 100L));
        assertEquals(LoanStatus.BORROWED, l.getStatus());
    }

    @Test
    void return_staffCanReturnForOthers() {
        User staff = user(3L, "librarian", Role.LIBRARIAN);
        Loan l = loan(100L, member, book, today, today.plusDays(14), LoanStatus.BORROWED);
        book.setAvailableCopies(2);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("librarian")).thenReturn(Optional.of(staff));
        when(books.findByIdForUpdate(10L)).thenReturn(Optional.of(book));
        assertEquals(LoanStatus.RETURNED, service.giveBack("librarian", 100L).status());
    }

    @Test
    void return_alreadyReturned_throws409() {
        Loan l = loan(100L, member, book, today, today.plusDays(14), LoanStatus.RETURNED);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        assertApi(HttpStatus.CONFLICT, () -> service.giveBack("member1", 100L));
        verify(books, never()).findByIdForUpdate(any());
    }

    @Test
    void return_loanNotFound_throws404() {
        when(loans.findByIdForUpdate(7L)).thenReturn(Optional.empty());
        assertApi(HttpStatus.NOT_FOUND, () -> service.giveBack("member1", 7L));
    }

    @Test
    void return_locksLoanRow_beforeChangingStock() {
        Loan l = loan(100L, member, book, today, today.plusDays(14), LoanStatus.BORROWED);
        book.setAvailableCopies(2);
        when(loans.findByIdForUpdate(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member1")).thenReturn(Optional.of(member));
        when(books.findByIdForUpdate(10L)).thenReturn(Optional.of(book));
        service.giveBack("member1", 100L);
        verify(loans).findByIdForUpdate(100L);
        verify(loans, never()).findById(any());
    }

    @Test
    void getLoan_otherMember_throws403() {
        User other = user(2L, "member2", Role.MEMBER);
        Loan l = loan(100L, member, book, today, today.plusDays(14), LoanStatus.BORROWED);
        when(loans.findById(100L)).thenReturn(Optional.of(l));
        when(users.findByUsername("member2")).thenReturn(Optional.of(other));
        assertApi(HttpStatus.FORBIDDEN, () -> service.get("member2", 100L));
    }
}