package com.pumpkin.core.mapper;

import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = PhotoUrlMapper.class)
public interface OfferingMapper {

	@Mapping(target = "categoryId", source = "category.id")
	OfferingDTO toDTO(OfferingEntity entity);

	List<OfferingDTO> toDTOs(List<OfferingEntity> entities);

	@Mapping(target = "url", source = "storageKey", qualifiedByName = PhotoUrlMapper.TO_PHOTO_URL)
	PhotoDTO toDTO(OfferingPhotoEntity entity);

}
