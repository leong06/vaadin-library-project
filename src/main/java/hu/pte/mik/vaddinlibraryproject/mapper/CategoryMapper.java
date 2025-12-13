package hu.pte.mik.vaddinlibraryproject.mapper;

import hu.pte.mik.vaddinlibraryproject.dto.CategoryDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDTO toDTO(Category category);

    List<CategoryDTO> toDTOList(List<Category> categories);

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryDTO categoryDTO);
}
