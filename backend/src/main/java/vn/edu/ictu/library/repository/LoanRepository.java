package vn.edu.ictu.library.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ictu.library.entity.*;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByUserAndStatus(User user, LoanStatus status);
    boolean existsByUserAndBookAndStatus(User user, Book book, LoanStatus status);
    boolean existsByBookAndStatus(Book book, LoanStatus status);
    /** Sách đã từng có phiếu mượn (kể cả đã trả) thì không được xóa, vì phiếu cũ vẫn tham chiếu tới sách. */
    boolean existsByBook(Book book);
    List<Loan> findByUserOrderByIdDesc(User user);
    List<Loan> findByStatusOrderByIdDesc(LoanStatus status);
    List<Loan> findAllByOrderByIdDesc();

    /** Khóa ghi dòng phiếu mượn khi trả sách, tránh hai request cùng trả một phiếu làm tăng số bản sai. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findByIdForUpdate(@Param("id") Long id);
}