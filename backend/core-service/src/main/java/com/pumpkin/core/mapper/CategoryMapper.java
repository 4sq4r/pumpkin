package com.pumpkin.core.mapper;

import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.model.entity.CategoryEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = PhotoUrlMapper.class)
public interface CategoryMapper {

	@Mapping(target = "photoUrl", source = "photoKey", qualifiedByName = PhotoUrlMapper.TO_PHOTO_URL)
	@Mapping(target = "offeringIds", ignore = true)
	CategoryDTO toDTO(CategoryEntity entity);

	List<CategoryDTO> toDTOs(List<CategoryEntity> entities);

}
