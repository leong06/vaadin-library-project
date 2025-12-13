package hu.pte.mik.vaddinlibraryproject.mapper;

import hu.pte.mik.vaddinlibraryproject.dto.MemberDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MemberMapper {

    MemberDTO toDTO(Member member);

    List<MemberDTO> toDTOList(List<Member> members);

    @Mapping(target = "id", ignore = true)
    Member toEntity(MemberDTO memberDTO);
}
