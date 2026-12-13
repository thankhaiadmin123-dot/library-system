package vn.edu.ictu.library.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ictu.library.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);

    /** Dùng khi nạp dữ liệu mẫu: tìm sách theo ISBN để điền phần mô tả còn trống. */
    Optional<Book> findByIsbn(String isbn);

    /** Khóa bi quan (SELECT ... FOR UPDATE) để tránh tranh chấp khi nhiều người cùng mượn/trả một sách. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    @Query("select b from Book b where "
            + "(:kw is null or lower(b.title) like lower(concat('%', :kw, '%')) "
            + "or lower(b.author) like lower(concat('%', :kw, '%')) or b.isbn like concat('%', :kw, '%')) "
            + "and (:cat is null or b.category = :cat)")
    Page<Book> search(@Param("kw") String keyword, @Param("cat") String category, Pageable pageable);

    @Query("select distinct b.category from Book b order by b.category")
    List<String> findCategories();
}