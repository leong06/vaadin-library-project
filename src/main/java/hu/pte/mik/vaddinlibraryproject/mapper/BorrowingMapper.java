package hu.pte.mik.vaddinlibraryproject.mapper;

import hu.pte.mik.vaddinlibraryproject.dto.BorrowingDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Borrowing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {BookMapper.class, MemberMapper.class})
public interface BorrowingMapper {

    @Mapping(target = "overdue", expression = "java(borrowing.isOverdue())")
    BorrowingDTO toDTO(Borrowing borrowing);

    List<BorrowingDTO> toDTOList(List<Borrowing> borrowings);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "book", ignore = true)
    @Mapping(target = "member", ignore = true)
    Borrowing toEntity(BorrowingDTO borrowingDTO);
}
