package vn.edu.ictu.library.service;

import java.io.IOException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.ictu.library.dto.Dtos.BookDto;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.BookCover;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.BookCoverRepository;
import vn.edu.ictu.library.repository.BookRepository;

@Service
@RequiredArgsConstructor
public class CoverService {
    public static final long MAX_BYTES = 2L * 1024 * 1024;

    private final BookRepository books;
    private final BookCoverRepository covers;

    @Transactional
    public BookDto save(Long bookId, MultipartFile file) {
        Book b = find(bookId);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Chưa chọn tệp ảnh");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Ảnh quá lớn, tối đa 2 MB");
        }
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không đọc được tệp ảnh");
        }
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!looksLikeImage(type, data)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Chỉ chấp nhận ảnh PNG, JPEG, GIF hoặc WebP");
        }
        BookCover c = covers.findById(bookId).orElseGet(BookCover::new);
        c.setBookId(bookId);
        c.setContentType(type);
        c.setData(data);
        covers.save(c);
        b.setCoverType(type);
        return BookService.toDto(books.save(b));
    }

    public BookCover get(Long bookId) {
        return covers.findById(bookId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sách chưa có ảnh bìa"));
    }

    @Transactional
    public BookDto remove(Long bookId) {
        Book b = find(bookId);
        removeIfExists(bookId);
        b.setCoverType(null);
        return BookService.toDto(books.save(b));
    }

    @Transactional
    public void removeIfExists(Long bookId) {
        if (covers.existsById(bookId)) {
            covers.deleteById(bookId);
        }
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
    }

    /** Kiểm tra cả kiểu khai báo lẫn byte đầu tệp (chống đổi đuôi tệp để lách). SVG cố ý không được nhận. */
    static boolean looksLikeImage(String type, byte[] d) {
        return switch (type) {
            case "image/png" -> d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G';
            case "image/jpeg" -> d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8;
            case "image/gif" -> d.length > 6 && d[0] == 'G' && d[1] == 'I' && d[2] == 'F';
            case "image/webp" -> d.length > 12 && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                    && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P';
            default -> false;
        };
    }
}