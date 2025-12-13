package hu.pte.mik.vaddinlibraryproject.repository;

import hu.pte.mik.vaddinlibraryproject.entity.BorrowStatus;
import hu.pte.mik.vaddinlibraryproject.entity.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findByMemberId(Long memberId);

    List<Borrowing> findByBookId(Long bookId);

    List<Borrowing> findByStatus(BorrowStatus status);

    @Query("SELECT COUNT(b) FROM Borrowing b WHERE b.book.id = :bookId AND b.status = 'ACTIVE'")
    Long countActiveByBookId(Long bookId);

    @Query("SELECT b FROM Borrowing b WHERE b.status = 'ACTIVE' AND b.dueDate < :today")
    List<Borrowing> findOverdue(LocalDate today);

    @Query("SELECT COUNT(b) > 0 FROM Borrowing b " +
            "WHERE b.member.id = :memberId AND b.book.id = :bookId AND b.status = 'ACTIVE'")
    boolean existsActiveByMemberAndBook(Long memberId, Long bookId);
}
