package com.pumpkin.core.facade;

import com.pumpkin.core.model.dto.CategoryDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public interface CategoryFacade {

	CategoryDTO saveOne(CategoryDTO dto);

	CategoryDTO updateOne(UUID id, CategoryDTO dto);

	CategoryDTO findOne(UUID id);

	List<CategoryDTO> findAll();

	void deleteOne(UUID id);

	CategoryDTO uploadPhoto(UUID id, MultipartFile file);

	void deletePhoto(UUID id);

}
