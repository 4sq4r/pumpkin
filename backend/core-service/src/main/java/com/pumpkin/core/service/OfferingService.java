package com.pumpkin.core.service;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.repository.OfferingRepository;
import com.pumpkin.core.util.ErrorMessageSource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OfferingService {

	private static final int PRICE_DECIMAL_PLACES = 2;

	private final OfferingRepository repository;

	@Transactional(rollbackFor = Exception.class)
	public OfferingEntity saveOne(CategoryEntity category, String name, String description, BigDecimal price) {
		OfferingEntity entity = new OfferingEntity();
		fill(entity, category, name, description, price);
		return repository.save(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public OfferingEntity updateOne(UUID id, CategoryEntity category, String name, String description,
			BigDecimal price) {
		OfferingEntity entity = findById(id);
		fill(entity, category, name, description, price);
		return repository.save(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public List<OfferingEntity> assignCategory(Collection<UUID> ids, CategoryEntity category) {
		Set<UUID> uniqueIds = Set.copyOf(ids);
		List<OfferingEntity> offerings = repository.findAllById(uniqueIds);
		if (offerings.size() != uniqueIds.size()) {
			throw new CustomException(HttpStatus.NOT_FOUND,
					ErrorMessageSource.OFFERINGS_NOT_FOUND.getText(missingIds(uniqueIds, offerings)));
		}
		offerings.forEach(offering -> offering.setCategory(category));
		return repository.saveAll(offerings);
	}

	public OfferingEntity findById(UUID id) {
		return repository.findWithPhotosById(id)
			.orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND,
					ErrorMessageSource.OFFERING_NOT_FOUND.getText(id)));
	}

	public List<OfferingEntity> findAll(UUID categoryId) {
		if (categoryId == null) {
			return repository.findAllByOrderByNameAsc();
		}
		return repository.findAllByCategoryIdOrderByNameAsc(categoryId);
	}

	public boolean existsByCategoryId(UUID categoryId) {
		return repository.existsByCategoryId(categoryId);
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteOne(OfferingEntity entity) {
		repository.delete(entity);
	}

	private static List<UUID> missingIds(Set<UUID> requestedIds, List<OfferingEntity> found) {
		Set<UUID> foundIds = found.stream().map(OfferingEntity::getId).collect(Collectors.toSet());
		return requestedIds.stream().filter(id -> !foundIds.contains(id)).sorted().toList();
	}

	private static void fill(OfferingEntity entity, CategoryEntity category, String name, String description,
			BigDecimal price) {
		entity.setCategory(category);
		entity.setName(name.trim());
		entity.setDescription(StringUtils.hasText(description) ? description.trim() : null);
		entity.setPrice(price.setScale(PRICE_DECIMAL_PLACES, RoundingMode.UNNECESSARY));
	}

}
