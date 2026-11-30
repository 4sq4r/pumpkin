package com.pumpkin.core.facade.implementation;

import com.pumpkin.core.facade.CategoryFacade;
import com.pumpkin.core.mapper.CategoryMapper;
import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.processor.CategoryProcessor;
import com.pumpkin.core.service.CategoryService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class DefaultCategoryFacade implements CategoryFacade {

	private final CategoryMapper mapper;
	private final CategoryService service;
	private final CategoryProcessor processor;

	@Override
	public CategoryDTO saveOne(CategoryDTO dto) {
		return mapper.toDTO(processor.saveOne(dto.getName(), dto.getDescription(), dto.getOfferingIds()));
	}

	@Override
	public CategoryDTO updateOne(UUID id, CategoryDTO dto) {
		return mapper.toDTO(service.updateOne(id, dto.getName(), dto.getDescription()));
	}

	@Override
	public CategoryDTO findOne(UUID id) {
		return mapper.toDTO(service.findById(id));
	}

	@Override
	public List<CategoryDTO> findAll() {
		return mapper.toDTOs(service.findAll());
	}

	@Override
	public void deleteOne(UUID id) {
		processor.deleteOne(id);
	}

	@Override
	public CategoryDTO uploadPhoto(UUID id, MultipartFile file) {
		return mapper.toDTO(processor.uploadPhoto(id, file));
	}

	@Override
	public void deletePhoto(UUID id) {
		processor.deletePhoto(id);
	}

}
