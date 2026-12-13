package vn.edu.ictu.library.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.BookCover;
import vn.edu.ictu.library.service.BookService;
import vn.edu.ictu.library.service.CoverService;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService books;
    private final CoverService covers;

    @GetMapping
    public PageResponse<BookDto> search(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return books.search(keyword, category, page, size);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return books.categories();
    }

    @GetMapping("/{id}")
    public BookDto get(@PathVariable Long id) {
        return books.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto create(@Valid @RequestBody BookRequest r) {
        return books.create(r);
    }

    @PutMapping("/{id}")
    public BookDto update(@PathVariable Long id, @Valid @RequestBody BookRequest r) {
        return books.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        books.delete(id);
        covers.removeIfExists(id);
    }

    /** Công khai (thẻ img không gửi được token); không nhạy cảm. */
    @GetMapping("/{id}/cover")
    public ResponseEntity<byte[]> cover(@PathVariable Long id) {
        BookCover c = covers.get(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(c.getContentType()))
                .cacheControl(CacheControl.noCache())
                .body(c.getData());
    }

    @PostMapping(value = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookDto uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return covers.save(id, file);
    }

    @DeleteMapping("/{id}/cover")
    public BookDto deleteCover(@PathVariable Long id) {
        return covers.remove(id);
    }
}