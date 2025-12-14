package hu.pte.mik.vaddinlibraryproject.controller;

import hu.pte.mik.vaddinlibraryproject.dto.BorrowingDTO;
import hu.pte.mik.vaddinlibraryproject.service.BorrowingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;

    @GetMapping
    public ResponseEntity<List<BorrowingDTO>> getAllBorrowings() {
        List<BorrowingDTO> borrowings = borrowingService.listAllBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowingDTO> getBorrowingById(@PathVariable Long id) {
        BorrowingDTO borrowing = borrowingService.loadBorrowing(id);
        return ResponseEntity.ok(borrowing);
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BorrowingDTO>> getBorrowingsByMember(@PathVariable Long memberId) {
        List<BorrowingDTO> borrowings = borrowingService.listBorrowingsByMember(memberId);
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BorrowingDTO>> getActiveBorrowings() {
        List<BorrowingDTO> borrowings = borrowingService.listActiveBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowingDTO>> getOverdueBorrowings() {
        List<BorrowingDTO> borrowings = borrowingService.listOverdueBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @PostMapping
    public ResponseEntity<BorrowingDTO> createBorrowing(@RequestBody BorrowingDTO borrowingDTO) {
        BorrowingDTO created = borrowingService.create(borrowingDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BorrowingDTO> updateBorrowing(@PathVariable Long id, @RequestBody BorrowingDTO borrowingDTO) {
        BorrowingDTO updated = borrowingService.edit(id, borrowingDTO);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowingDTO> returnBook(@PathVariable Long id) {
        BorrowingDTO returned = borrowingService.returnBook(id);
        return ResponseEntity.ok(returned);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBorrowing(@PathVariable Long id) {
        borrowingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
