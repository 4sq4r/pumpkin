package com.pumpkin.core.service;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.repository.CategoryRepository;
import com.pumpkin.core.util.ErrorMessageSource;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CategoryService {

	private final CategoryRepository repository;

	@Transactional(rollbackFor = Exception.class)
	public CategoryEntity saveOne(String name, String description) {
		String trimmedName = name.trim();
		if (repository.existsByNameIgnoreCase(trimmedName)) {
			throw alreadyExists(trimmedName);
		}
		CategoryEntity entity = new CategoryEntity();
		fill(entity, trimmedName, description);
		return repository.save(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public CategoryEntity updateOne(UUID id, String name, String description) {
		CategoryEntity entity = findById(id);
		String trimmedName = name.trim();
		if (repository.existsByNameIgnoreCaseAndIdNot(trimmedName, id)) {
			throw alreadyExists(trimmedName);
		}
		fill(entity, trimmedName, description);
		return repository.save(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public CategoryEntity updatePhotoKey(CategoryEntity entity, String photoKey) {
		entity.setPhotoKey(photoKey);
		return repository.save(entity);
	}

	public CategoryEntity findById(UUID id) {
		return repository.findById(id)
			.orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND,
					ErrorMessageSource.CATEGORY_NOT_FOUND.getText(id)));
	}

	public List<CategoryEntity> findAll() {
		return repository.findAllByOrderByNameAsc();
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteOne(CategoryEntity entity) {
		repository.delete(entity);
	}

	private static void fill(CategoryEntity entity, String name, String description) {
		entity.setName(name);
		entity.setDescription(StringUtils.hasText(description) ? description.trim() : null);
	}

	private static CustomException alreadyExists(String name) {
		return new CustomException(HttpStatus.CONFLICT, ErrorMessageSource.CATEGORY_ALREADY_EXISTS.getText(name));
	}

}
