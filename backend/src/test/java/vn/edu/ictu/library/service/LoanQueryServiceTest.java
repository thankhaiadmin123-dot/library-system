package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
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
import vn.edu.ictu.library.repository.*;
import vn.edu.ictu.library.service.LoanService;

@ExtendWith(MockitoExtension.class)
class LoanQueryServiceTest {

    @Mock
    LoanRepository loans;

    @Mock
    BookRepository books;

    @Mock
    UserRepository users;

    private final LocalDate today =
            LocalDate.of(2026, 12, 1);

    private LoanService service;
    private User member;
    private Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-01T00:00:00Z"),
                ZoneOffset.UTC
        );

        service = new LoanService(
                loans, books, users, clock
        );

        member = user(
                1L, "member1", Role.MEMBER
        );

        book = book(
                10L, "Clean Code", 3, 2
        );
    }

    // Kiểm tra tiền phạt hiện tại
    @Test
    void all_activeLoans_calculatesCurrentFine() {
        Loan late = loan(
                1L, member, book,
                today.minusDays(16),
                today.minusDays(2),
                LoanStatus.BORROWED
        );

        Loan onTime = loan(
                2L, member, book,
                today.minusDays(14),
                today,
                LoanStatus.BORROWED
        );

        when(loans.findAllByOrderByIdDesc())
                .thenReturn(List.of(onTime, late));

        List<LoanDto> result = service.all(null);

        assertEquals(2, result.size());
        assertEquals(0L, result.get(0).fine());
        assertEquals(10000L, result.get(1).fine());

        assertEquals(10L, result.get(1).bookId());
        assertEquals("member1", result.get(1).username());
        assertNull(result.get(1).returnDate());

        verify(loans).findAllByOrderByIdDesc();
    }

    // Tiền phạt không tăng sau khi đã trả sách
    @Test
    void all_returnedLoans_keepsOriginalFine() {
        Loan returned = loan(
                3L, member, book,
                today.minusDays(30),
                today.minusDays(16),
                LoanStatus.RETURNED
        );

        returned.setReturnDate(today.minusDays(15));
        returned.setFine(5000L);

        when(loans.findByStatusOrderByIdDesc(
                LoanStatus.RETURNED))
                .thenReturn(List.of(returned));

        LoanDto result =
                service.all(LoanStatus.RETURNED).get(0);

        assertEquals(5000L, result.fine());

        assertEquals(
                today.minusDays(15),
                result.returnDate()
        );

        assertEquals(
                LoanStatus.RETURNED,
                result.status()
        );

        verify(loans, never()).findAllByOrderByIdDesc();
    }

    // Kiểm tra lọc phiếu đang mượn
    @Test
    void all_borrowedStatus_usesRepositoryFilter() {
        Loan active = loan(
                4L, member, book,
                today,
                today.plusDays(14),
                LoanStatus.BORROWED
        );

        when(loans.findByStatusOrderByIdDesc(
                LoanStatus.BORROWED))
                .thenReturn(List.of(active));

        List<LoanDto> result =
                service.all(LoanStatus.BORROWED);

        assertEquals(1, result.size());

        assertEquals(
                LoanStatus.BORROWED,
                result.get(0).status()
        );

        verify(loans).findByStatusOrderByIdDesc(
                LoanStatus.BORROWED
        );
    }

    // Kiểm tra khi chưa có phiếu mượn
    @Test
    void all_empty_returnsEmptyList() {
        when(loans.findAllByOrderByIdDesc())
                .thenReturn(List.of());

        assertTrue(service.all(null).isEmpty());
    }

    // Hội viên chỉ lấy danh sách của mình
    @Test
    void myLoans_loadsOnlyCurrentUser() {
        Loan active = loan(
                5L, member, book,
                today,
                today.plusDays(14),
                LoanStatus.BORROWED
        );

        when(users.findByUsername("member1"))
                .thenReturn(Optional.of(member));

        when(loans.findByUserOrderByIdDesc(member))
                .thenReturn(List.of(active));

        List<LoanDto> result =
                service.myLoans("member1");

        assertEquals(1, result.size());

        assertEquals(
                "member1",
                result.get(0).username()
        );

        verify(loans).findByUserOrderByIdDesc(member);

        verify(loans, never()).findAllByOrderByIdDesc();
    }

    // Kiểm tra chủ phiếu được xem phiếu của mình
    @Test
    void get_ownerCanReadOwnLoan() {
        Loan active = loan(
                6L, member, book,
                today,
                today.plusDays(14),
                LoanStatus.BORROWED
        );

        when(loans.findById(6L))
                .thenReturn(Optional.of(active));

        when(users.findByUsername("member1"))
                .thenReturn(Optional.of(member));

        LoanDto result =
                service.get("member1", 6L);

        assertEquals(6L, result.id());
        assertEquals("Clean Code", result.bookTitle());
    }

    // Admin được xem phiếu của hội viên
    @Test
    void get_adminCanReadAnotherUsersLoan() {
        User admin = user(
                2L, "admin", Role.ADMIN
        );

        Loan active = loan(
                7L, member, book,
                today,
                today.plusDays(14),
                LoanStatus.BORROWED
        );

        when(loans.findById(7L))
                .thenReturn(Optional.of(active));

        when(users.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        assertEquals(
                "member1",
                service.get("admin", 7L).username()
        );
    }

    // Phiếu không tồn tại phải trả lỗi 404
    @Test
    void get_missingLoan_returns404() {
        when(loans.findById(99L))
                .thenReturn(Optional.empty());

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.get("member1", 99L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                ex.getStatus()
        );

        verifyNoInteractions(users);
    }
}