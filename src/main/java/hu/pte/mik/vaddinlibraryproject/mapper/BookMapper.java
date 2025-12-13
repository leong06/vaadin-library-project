package hu.pte.mik.vaddinlibraryproject.mapper;


import hu.pte.mik.vaddinlibraryproject.dto.BookDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class, AuthorMapper.class})
public interface BookMapper {

    BookDTO toDTO(Book book);

    List<BookDTO> toDTOList(List<Book> books);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "authors", ignore = true)
    Book toEntity(BookDTO bookDTO);
}
