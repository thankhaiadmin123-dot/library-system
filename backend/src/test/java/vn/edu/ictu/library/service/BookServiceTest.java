package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.*;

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
import vn.edu.ictu.library.dto.Dtos.BookDto;
import vn.edu.ictu.library.dto.Dtos.BookRequest;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.LoanStatus;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.BookRepository;
import vn.edu.ictu.library.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock BookRepository books;
    @Mock LoanRepository loans;
    @InjectMocks BookService service;

    // THAY ĐỔI 1: BookRequest giờ có 6 trường, thêm mô tả (null = không có)
    private BookRequest req(String isbn, int total) {
        return new BookRequest(isbn, "Tiêu đề", "Tác giả", "Test", total, null);
    }

    @Test
    void create_duplicateIsbn_throws409() {
        when(books.existsByIsbn("X")).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class, () -> service.create(req("X", 2)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(books, never()).save(any());
    }

    @Test
    void create_setsAvailableEqualsTotal() {
        when(books.existsByIsbn("NEW")).thenReturn(false);
        when(books.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        BookDto dto = service.create(req("NEW", 4));
        assertEquals(4, dto.totalCopies());
        assertEquals(4, dto.availableCopies());
    }

    // THAY ĐỔI 2 (test mới): mô tả được lưu và trả về; mô tả trống thì lưu null
    @Test
    void create_savesTrimmedDescription_andBlankBecomesNull() {
        when(books.existsByIsbn(anyString())).thenReturn(false);
        when(books.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        BookDto withText = service.create(new BookRequest("D1", "T", "A", "C", 1, "  Cốt truyện ngắn  "));
        BookDto blank = service.create(new BookRequest("D2", "T", "A", "C", 1, "   "));
        assertEquals("Cốt truyện ngắn", withText.description());
        assertNull(blank.description());
    }

    @Test
    void update_reduceBelowBorrowed_throws400() {
        Book b = book(1L, "A", 5, 1);        // 4 bản đang được mượn
        when(books.findById(1L)).thenReturn(Optional.of(b));
        ApiException ex = assertThrows(ApiException.class, () -> service.update(1L, req("ISBN-1", 3)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void update_increaseTotal_increasesAvailable() {
        Book b = book(1L, "A", 5, 1);
        when(books.findById(1L)).thenReturn(Optional.of(b));
        when(books.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        BookDto dto = service.update(1L, req("ISBN-1", 7));
        assertEquals(7, dto.totalCopies());
        assertEquals(3, dto.availableCopies());
    }

    @Test
    void delete_withActiveLoans_throws409() {
        Book b = book(1L, "A", 2, 1);
        when(books.findById(1L)).thenReturn(Optional.of(b));
        when(loans.existsByBookAndStatus(b, LoanStatus.BORROWED)).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class, () -> service.delete(1L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(books, never()).delete(any());
    }

    @Test
    void delete_noLoans_deletesBook() {
        Book b = book(1L, "A", 2, 2);
        when(books.findById(1L)).thenReturn(Optional.of(b));
        service.delete(1L);
        verify(books).delete(b);
    }

    @Test
    void get_missing_throws404() {
        when(books.findById(5L)).thenReturn(Optional.empty());
        ApiException ex = assertThrows(ApiException.class, () -> service.get(5L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void search_blankFilters_passNull() {
        when(books.search(isNull(), isNull(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        assertEquals(0, service.search("   ", " ", -3, 1000).content().size());
        verify(books).search(isNull(), isNull(), argThat(p -> p.getPageNumber() == 0 && p.getPageSize() == 100));
    }
}