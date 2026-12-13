package vn.edu.ictu.library.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.LoanStatus;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.BookRepository;
import vn.edu.ictu.library.repository.LoanRepository;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository books;
    private final LoanRepository loans;

    public static BookDto toDto(Book b) {
        return new BookDto(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                b.getTotalCopies(), b.getAvailableCopies(), b.getDescription(), b.getCoverType() != null);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public PageResponse<BookDto> search(String keyword, String category, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("id"));
        Page<Book> p = books.search(blankToNull(keyword), blankToNull(category), pageable);
        return new PageResponse<>(p.getContent().stream().map(BookService::toDto).toList(),
                p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    public List<String> categories() {
        return books.findCategories();
    }

    public BookDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public BookDto create(BookRequest r) {
        // SỬA 1: cắt khoảng trắng TRƯỚC khi kiểm tra trùng (bản lưu cũng đã được cắt trong apply)
        String isbn = r.isbn().trim();
        if (books.existsByIsbn(isbn)) {
            throw new ApiException(HttpStatus.CONFLICT, "ISBN đã tồn tại");
        }
        Book b = new Book();
        apply(b, r);
        b.setAvailableCopies(r.totalCopies());
        return toDto(books.save(b));
    }

    @Transactional
    public BookDto update(Long id, BookRequest r) {
        Book b = find(id);
        // SỬA 2: so sánh bằng ISBN đã cắt khoảng trắng
        String isbn = r.isbn().trim();
        if (!b.getIsbn().equals(isbn) && books.existsByIsbn(isbn)) {
            throw new ApiException(HttpStatus.CONFLICT, "ISBN đã tồn tại");
        }
        int newAvailable = b.getAvailableCopies() + (r.totalCopies() - b.getTotalCopies());
        if (newAvailable < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tổng số bản không được nhỏ hơn số bản đang được mượn");
        }
        apply(b, r);
        b.setAvailableCopies(newAvailable);
        return toDto(books.save(b));
    }

    @Transactional
    public void delete(Long id) {
        Book b = find(id);
        if (loans.existsByBookAndStatus(b, LoanStatus.BORROWED)) {
            throw new ApiException(HttpStatus.CONFLICT, "Không thể xóa sách đang có người mượn");
        }
        // SỬA 3: sách đã có lịch sử mượn/trả (phiếu cũ vẫn tham chiếu) thì báo rõ thay vì lỗi ràng buộc chung chung
        if (loans.existsByBook(b)) {
            throw new ApiException(HttpStatus.CONFLICT, "Sách đã có lịch sử mượn/trả nên không thể xóa");
        }
        books.delete(b);
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
    }

    private void apply(Book b, BookRequest r) {
        b.setIsbn(r.isbn().trim());
        b.setTitle(r.title().trim());
        b.setAuthor(r.author().trim());
        b.setCategory(r.category().trim());
        // lưu mô tả; để trống thì lưu null
        b.setDescription(r.description() == null || r.description().isBlank() ? null : r.description().trim());
        b.setTotalCopies(r.totalCopies());
    }
}