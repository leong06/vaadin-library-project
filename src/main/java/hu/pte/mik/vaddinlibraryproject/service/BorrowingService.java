package hu.pte.mik.vaddinlibraryproject.service;

import hu.pte.mik.vaddinlibraryproject.dto.BorrowingDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Book;
import hu.pte.mik.vaddinlibraryproject.entity.BorrowStatus;
import hu.pte.mik.vaddinlibraryproject.entity.Borrowing;
import hu.pte.mik.vaddinlibraryproject.entity.Member;
import hu.pte.mik.vaddinlibraryproject.mapper.BorrowingMapper;
import hu.pte.mik.vaddinlibraryproject.repository.BookRepository;
import hu.pte.mik.vaddinlibraryproject.repository.BorrowingRepository;
import hu.pte.mik.vaddinlibraryproject.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final BorrowingMapper borrowingMapper;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public List<BorrowingDTO> listAllBorrowings() {
        List<Borrowing> borrowings = borrowingRepository.findAll();
        return borrowingMapper.toDTOList(borrowings);
    }

    @Transactional(readOnly = true)
    public BorrowingDTO loadBorrowing(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing not found with id: " + id));
        return borrowingMapper.toDTO(borrowing);
    }

    @Transactional(readOnly = true)
    public List<BorrowingDTO> listBorrowingsByMember(Long memberId) {
        List<Borrowing> borrowings = borrowingRepository.findByMemberId(memberId);
        return borrowingMapper.toDTOList(borrowings);
    }

    @Transactional(readOnly = true)
    public List<BorrowingDTO> listActiveBorrowings() {
        List<Borrowing> borrowings = borrowingRepository.findByStatus(BorrowStatus.ACTIVE);
        return borrowingMapper.toDTOList(borrowings);
    }

    @Transactional(readOnly = true)
    public List<BorrowingDTO> listOverdueBorrowings() {
        List<Borrowing> borrowings = borrowingRepository.findOverdue(LocalDate.now());
        return borrowingMapper.toDTOList(borrowings);
    }

    @Transactional
    public BorrowingDTO create(BorrowingDTO dto) {
        Borrowing borrowing = new Borrowing();

        Book book = bookRepository.findById(dto.book().id())
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + dto.book().id()));
        borrowing.setBook(book);

        Member member = memberRepository.findById(dto.member().id())
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + dto.member().id()));
        borrowing.setMember(member);

        borrowing.setBorrowDate(dto.borrowDate() != null ? dto.borrowDate() : LocalDate.now());
        borrowing.setDueDate(dto.dueDate());
        borrowing.setReturnDate(dto.returnDate());
        borrowing.setStatus(dto.status() != null ? dto.status() : BorrowStatus.ACTIVE);

        Borrowing saved = borrowingRepository.save(borrowing);
        return borrowingMapper.toDTO(saved);
    }

    @Transactional
    public BorrowingDTO returnBook(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing not found with id: " + id));

        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus(BorrowStatus.RETURNED);

        Borrowing saved = borrowingRepository.save(borrowing);
        return borrowingMapper.toDTO(saved);
    }

    @Transactional
    public BorrowingDTO edit(Long id, BorrowingDTO dto) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing not found with id: " + id));

        if (dto.book() != null && dto.book().id() != null) {
            Book book = bookRepository.findById(dto.book().id())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + dto.book().id()));
            borrowing.setBook(book);
        }

        if (dto.member() != null && dto.member().id() != null) {
            Member member = memberRepository.findById(dto.member().id())
                    .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + dto.member().id()));
            borrowing.setMember(member);
        }

        borrowing.setBorrowDate(dto.borrowDate());
        borrowing.setDueDate(dto.dueDate());
        borrowing.setReturnDate(dto.returnDate());
        borrowing.setStatus(dto.status());

        Borrowing saved = borrowingRepository.save(borrowing);
        return borrowingMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing not found with id: " + id));
        borrowingRepository.delete(borrowing);
    }
}


