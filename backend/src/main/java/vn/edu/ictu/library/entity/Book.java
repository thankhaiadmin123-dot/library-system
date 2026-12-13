package vn.edu.ictu.library.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books", indexes = {@Index(columnList = "category"), @Index(columnList = "title")})
@Getter @Setter @NoArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String isbn;
    @Column(nullable = false, length = 255)
    private String title;
    @Column(nullable = false, length = 150)
    private String author;
    @Column(nullable = false, length = 80)
    private String category;
    @Column(nullable = false)
    private int totalCopies;
    @Column(nullable = false)
    private int availableCopies;
    @Column(length = 2000)
    private String description;
    /** Kiểu ảnh bìa (vd image/png); null nghĩa là chưa có ảnh. Dữ liệu ảnh nằm ở bảng book_covers. */
    @Column(length = 50)
    private String coverType;
}