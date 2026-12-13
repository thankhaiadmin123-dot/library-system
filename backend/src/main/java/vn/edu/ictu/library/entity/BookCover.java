package vn.edu.ictu.library.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "book_covers")
@Getter @Setter @NoArgsConstructor
public class BookCover {
    @Id
    private Long bookId;
    @Column(nullable = false, length = 50)
    private String contentType;
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] data;
}