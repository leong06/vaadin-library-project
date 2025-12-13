package hu.pte.mik.vaddinlibraryproject.dto;

import hu.pte.mik.vaddinlibraryproject.entity.BorrowStatus;

import java.time.LocalDate;

public record BorrowingDTO(
        Long id,

        BookDTO book,

        MemberDTO member,

        LocalDate borrowDate,

        LocalDate dueDate,

        LocalDate returnDate,

        BorrowStatus status,

        boolean overdue
) {

}

