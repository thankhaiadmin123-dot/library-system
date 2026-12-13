package vn.edu.ictu.library.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import vn.edu.ictu.library.entity.LoanStatus;
import vn.edu.ictu.library.entity.Role;

public final class Dtos {
    private Dtos() { }

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_]+$") String username,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 100) String email) { }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }

    public record AuthResponse(String token, String username, Role role) { }

    public record BookRequest(
            @NotBlank @Size(max = 30) String isbn,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 150) String author,
            @NotBlank @Size(max = 80) String category,
            @NotNull @Min(1) @Max(100000) Integer totalCopies,
            @Size(max = 2000) String description) { }

    public record BookDto(Long id, String isbn, String title, String author, String category,
                          int totalCopies, int availableCopies, String description, boolean hasCover) { }

    public record LoanRequest(@NotNull Long bookId) { }

    public record LoanDto(Long id, Long bookId, String bookTitle, String username, LocalDate borrowDate,
                          LocalDate dueDate, LocalDate returnDate, LoanStatus status, long fine) { }

    public record UserDto(Long id, String username, String fullName, String email, Role role, boolean active) { }

    public record RoleRequest(@NotNull Role role) { }

    public record ActiveRequest(@NotNull Boolean active) { }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) { }

    public record ErrorResponse(int status, String message, Instant timestamp) {
        public ErrorResponse(int status, String message) {
            this(status, message, Instant.now());
        }
    }
}