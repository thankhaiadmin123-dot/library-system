package vn.edu.ictu.library.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ictu.library.dto.Dtos.LoanDto;
import vn.edu.ictu.library.entity.*;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.BookRepository;
import vn.edu.ictu.library.repository.LoanRepository;
import vn.edu.ictu.library.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class LoanService {
    public static final int LOAN_DAYS = 14;
    public static final int MAX_ACTIVE_LOANS = 5;
    public static final long FINE_PER_DAY = 5000L;

    private final LoanRepository loans;
    private final BookRepository books;
    private final UserRepository users;
    private final Clock clock;

    /** Tiền phạt = số ngày trễ hạn x 5.000đ; không trễ -> 0. */
    public static long calcFine(LocalDate due, LocalDate ref) {
        long late = ChronoUnit.DAYS.between(due, ref);
        return late > 0 ? late * FINE_PER_DAY : 0L;
    }

    private LoanDto toDto(Loan l) {
        long fine = l.getStatus() == LoanStatus.RETURNED ? l.getFine() : calcFine(l.getDueDate(), LocalDate.now(clock));
        return new LoanDto(l.getId(), l.getBook().getId(), l.getBook().getTitle(), l.getUser().getUsername(),
                l.getBorrowDate(), l.getDueDate(), l.getReturnDate(), l.getStatus(), fine);
    }

    @Transactional
    public LoanDto borrow(String username, Long bookId) {
        User user = findUser(username);
        Book book = books.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
        if (loans.countByUserAndStatus(user, LoanStatus.BORROWED) >= MAX_ACTIVE_LOANS) {
            throw new ApiException(HttpStatus.CONFLICT, "Đã đạt giới hạn " + MAX_ACTIVE_LOANS + " sách đang mượn");
        }
        if (loans.existsByUserAndBookAndStatus(user, book, LoanStatus.BORROWED)) {
            throw new ApiException(HttpStatus.CONFLICT, "Bạn đang mượn cuốn sách này");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Sách đã hết bản");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        LocalDate today = LocalDate.now(clock);
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setBorrowDate(today);
        loan.setDueDate(today.plusDays(LOAN_DAYS));
        loan.setStatus(LoanStatus.BORROWED);
        return toDto(loans.save(loan));
    }

    @Transactional
    public LoanDto giveBack(String username, Long loanId) {
        // Khóa phiếu mượn ngay từ đầu: hai request trả cùng một phiếu sẽ được xử lý tuần tự,
        // request thứ hai thấy trạng thái RETURNED và nhận 409 (không cộng bản sách lần nữa).
        Loan loan = loans.findByIdForUpdate(loanId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu mượn"));
        User actor = findUser(username);
        checkAccess(actor, loan);
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new ApiException(HttpStatus.CONFLICT, "Phiếu mượn đã được trả");
        }
        Book book = books.findByIdForUpdate(loan.getBook().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
        LocalDate today = LocalDate.now(clock);
        loan.setReturnDate(today);
        loan.setFine(calcFine(loan.getDueDate(), today));
        loan.setStatus(LoanStatus.RETURNED);
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        loans.save(loan);
        return toDto(loan);
    }

    @Transactional(readOnly = true)
    public LoanDto get(String username, Long loanId) {
        Loan loan = findLoan(loanId);
        checkAccess(findUser(username), loan);
        return toDto(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanDto> myLoans(String username) {
        return loans.findByUserOrderByIdDesc(findUser(username)).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanDto> all(LoanStatus status) {
        List<Loan> list = status == null ? loans.findAllByOrderByIdDesc() : loans.findByStatusOrderByIdDesc(status);
        return list.stream().map(this::toDto).toList();
    }

    /** Chống IDOR: hội viên chỉ truy cập phiếu của mình; thủ thư/quản trị truy cập mọi phiếu. */
    private void checkAccess(User actor, Loan loan) {
        boolean staff = actor.getRole() != Role.MEMBER;
        if (!staff && !loan.getUser().getId().equals(actor.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền với phiếu mượn này");
        }
    }

    private Loan findLoan(Long id) {
        return loans.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu mượn"));
    }

    private User findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Người dùng không tồn tại"));
    }
}