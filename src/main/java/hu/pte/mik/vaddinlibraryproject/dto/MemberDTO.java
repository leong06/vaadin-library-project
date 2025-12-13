package hu.pte.mik.vaddinlibraryproject.dto;

import java.time.LocalDate;

public record MemberDTO(
        Long id,
        String name,
        String email,
        LocalDate membershipDate
) {
}
