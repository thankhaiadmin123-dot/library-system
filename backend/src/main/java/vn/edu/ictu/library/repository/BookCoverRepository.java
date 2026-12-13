package vn.edu.ictu.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ictu.library.entity.BookCover;

public interface BookCoverRepository extends JpaRepository<BookCover, Long> { }