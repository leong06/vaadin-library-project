package hu.pte.mik.vaddinlibraryproject.mapper;


import hu.pte.mik.vaddinlibraryproject.dto.AuthorDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    AuthorDTO toDTO(Author author);

    List<AuthorDTO> toDTOList(List<Author> authors);

    @Mapping(target = "id", ignore = true)
    Author toEntity(AuthorDTO authorDTO);
}