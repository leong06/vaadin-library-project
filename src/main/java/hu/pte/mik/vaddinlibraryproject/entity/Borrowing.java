package hu.pte.mik.vaddinlibraryproject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    Book book;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id", nullable = false)
    Member member;

    @Column(name = "borrow_date", nullable = false)
    LocalDate borrowDate = LocalDate.now();

    @Column(name = "due_date", nullable = false)
    LocalDate dueDate;

    @Column(name = "return_date")
    LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    BorrowStatus status = BorrowStatus.ACTIVE;

    public boolean isOverdue() {
        return this.status == BorrowStatus.ACTIVE && LocalDate.now().isAfter(this.dueDate);
    }
}