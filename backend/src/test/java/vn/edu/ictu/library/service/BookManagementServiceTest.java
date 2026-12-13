package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.book;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.LoanStatus;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.*;
import vn.edu.ictu.library.service.BookService;

@ExtendWith(MockitoExtension.class)
class BookManagementServiceTest {

    @Mock
    BookRepository books;

    @Mock
    LoanRepository loans;

    @InjectMocks
    BookService service;

    private BookRequest request(String isbn, int total) {
        return new BookRequest(
                isbn,
                "Tên mới",
                "Tác giả",
                "Công nghệ",
                total,
                "  Mô tả mới  "
        );
    }

    // Không cho thêm ISBN trùng dù có khoảng trắng
    @Test
    void create_duplicateIsbnWithSpaces_returns409() {
        when(books.existsByIsbn("ISBN-1"))
                .thenReturn(true);

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.create(
                        request(" ISBN-1 ", 2)
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                ex.getStatus()
        );

        verify(books, never()).save(any());
    }

    // Không cho sửa ISBN thành ISBN của sách khác
    @Test
    void update_duplicateIsbn_doesNotChangeBook() {
        Book existing = book(
                1L, "Tên cũ", 5, 2
        );

        when(books.findById(1L))
                .thenReturn(Optional.of(existing));

        when(books.existsByIsbn("ISBN-2"))
                .thenReturn(true);

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.update(
                        1L,
                        request(" ISBN-2 ", 7)
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                ex.getStatus()
        );

        assertEquals(
                "Tên cũ",
                existing.getTitle()
        );

        assertEquals(
                2,
                existing.getAvailableCopies()
        );

        verify(books, never()).save(any());
    }

    // Cho phép chỉnh sửa thông tin nhưng giữ ISBN
    @Test
    void update_sameIsbnWithSpaces_updatesDetails() {
        Book existing = book(
                1L, "Tên cũ", 5, 2
        );

        when(books.findById(1L))
                .thenReturn(Optional.of(existing));

        when(books.save(any(Book.class)))
                .thenAnswer(i -> i.getArgument(0));

        BookDto result = service.update(
                1L,
                request(" ISBN-1 ", 5)
        );

        assertEquals("ISBN-1", result.isbn());
        assertEquals("Tên mới", result.title());
        assertEquals("Công nghệ", result.category());
        assertEquals("Mô tả mới", result.description());
        assertEquals(2, result.availableCopies());

        verify(books, never())
                .existsByIsbn(anyString());
    }

    // Kiểm tra giá trị biên của số lượng sách
    @Test
    void update_totalEqualsBorrowed_allowsZeroAvailable() {
        Book existing = book(
                1L, "Tên cũ", 5, 2
        );

        when(books.findById(1L))
                .thenReturn(Optional.of(existing));

        when(books.save(any(Book.class)))
                .thenAnswer(i -> i.getArgument(0));

        BookDto result = service.update(
                1L,
                request("ISBN-1", 3)
        );

        assertEquals(3, result.totalCopies());
        assertEquals(0, result.availableCopies());
    }

    // Không xóa sách đã có lịch sử mượn trả
    @Test
    void delete_withReturnedHistory_rejectsDeletion() {
        Book existing = book(
                1L, "Tên sách", 3, 3
        );

        when(books.findById(1L))
                .thenReturn(Optional.of(existing));

        when(loans.existsByBookAndStatus(
                existing,
                LoanStatus.BORROWED
        )).thenReturn(false);

        when(loans.existsByBook(existing))
                .thenReturn(true);

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.delete(1L)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                ex.getStatus()
        );

        verify(books, never()).delete(any());
    }

    // Tìm kiếm sách và xử lý khoảng trắng
    @Test
    void search_trimsFiltersAndMapsResult() {
        Book existing = book(
                1L, "Clean Code", 3, 2
        );

        when(books.search(
                eq("Clean"),
                eq("Test"),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<>(List.of(existing))
        );

        PageResponse<BookDto> result =
                service.search(
                        " Clean ",
                        " Test ",
                        0,
                        10
                );

        assertEquals(1L, result.totalElements());

        assertEquals(
                "Clean Code",
                result.content().get(0).title()
        );

        assertEquals(
                2,
                result.content().get(0).availableCopies()
        );
    }
}