package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.book;

import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import vn.edu.ictu.library.dto.Dtos.BookDto;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.BookCover;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.*;
import vn.edu.ictu.library.service.CoverService;

@ExtendWith(MockitoExtension.class)
class CoverServiceTest {

    @Mock
    BookRepository books;

    @Mock
    BookCoverRepository covers;

    @InjectMocks
    CoverService service;

    private Book existingBook() {
        Book b = book(
                1L, "Tên sách", 3, 3
        );

        when(books.findById(1L))
                .thenReturn(Optional.of(b));

        return b;
    }

    // Kiểm tra tải ảnh PNG hợp lệ
    @Test
    void save_validPng_savesImageAndCoverType() {
        Book b = existingBook();

        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+aLr0AAAAASUVORK5CYII="
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cover.png",
                "image/png",
                png
        );

        when(covers.findById(1L))
                .thenReturn(Optional.empty());

        when(books.save(b))
                .thenReturn(b);

        BookDto result = service.save(1L, file);

        ArgumentCaptor<BookCover> cap =
                ArgumentCaptor.forClass(BookCover.class);

        verify(covers).save(cap.capture());

        assertEquals(
                1L,
                cap.getValue().getBookId()
        );

        assertEquals(
                "image/png",
                cap.getValue().getContentType()
        );

        assertArrayEquals(
                png,
                cap.getValue().getData()
        );

        assertTrue(result.hasCover());
    }

    // Không cho tải tệp rỗng
    @Test
    void save_emptyFile_returns400() {
        existingBook();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.png",
                "image/png",
                new byte[0]
        );

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.save(1L, file)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                ex.getStatus()
        );

        verifyNoInteractions(covers);
    }

    // Không cho tải ảnh vượt quá 2 MB
    @Test
    void save_overTwoMegabytes_returns413() {
        existingBook();

        MultipartFile file =
                mock(MultipartFile.class);

        when(file.getSize())
                .thenReturn(
                        CoverService.MAX_BYTES + 1
                );

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.save(1L, file)
        );

        assertEquals(
                HttpStatus.PAYLOAD_TOO_LARGE,
                ex.getStatus()
        );

        verifyNoInteractions(covers);
    }

    // Không cho tải tệp giả mạo định dạng ảnh
    @Test
    void save_fakePng_returns400() {
        existingBook();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "fake.png",
                "image/png",
                "not a real image".getBytes()
        );

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.save(1L, file)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                ex.getStatus()
        );

        verify(covers, never()).save(any());
    }

    // Kiểm tra xóa ảnh bìa
    @Test
    void remove_existingCover_clearsCoverType() {
        Book b = existingBook();

        b.setCoverType("image/png");

        when(covers.existsById(1L))
                .thenReturn(true);

        when(books.save(b))
                .thenReturn(b);

        BookDto result = service.remove(1L);

        assertFalse(result.hasCover());

        assertNull(b.getCoverType());

        verify(covers).deleteById(1L);
    }
}