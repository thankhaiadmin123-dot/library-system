package vn.edu.ictu.library.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loans", indexes = {@Index(columnList = "user_id,status"), @Index(columnList = "book_id,status")})
@Getter @Setter @NoArgsConstructor
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private User user;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Book book;
    @Column(nullable = false)
    private LocalDate borrowDate;
    @Column(nullable = false)
    private LocalDate dueDate;
    private LocalDate returnDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private LoanStatus status = LoanStatus.BORROWED;
    private long fine;
}
