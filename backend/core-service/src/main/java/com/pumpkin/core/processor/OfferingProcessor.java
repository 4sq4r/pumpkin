package com.pumpkin.core.processor;

import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import com.pumpkin.core.service.CategoryService;
import com.pumpkin.core.service.OfferingPhotoService;
import com.pumpkin.core.service.OfferingService;
import com.pumpkin.core.service.S3Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class OfferingProcessor {

	private static final String PHOTO_FOLDER = "offerings/%s";

	private final OfferingService offeringService;
	private final CategoryService categoryService;
	private final OfferingPhotoService photoService;
	private final S3Service s3Service;

	public OfferingEntity saveOne(UUID categoryId, String name, String description, BigDecimal price) {
		return offeringService.saveOne(findCategoryIfSet(categoryId), name, description, price);
	}

	public OfferingEntity updateOne(UUID id, UUID categoryId, String name, String description, BigDecimal price) {
		return offeringService.updateOne(id, findCategoryIfSet(categoryId), name, description, price);
	}

	public void deleteOne(UUID id) {
		OfferingEntity offering = offeringService.findById(id);
		List<String> photoKeys = offering.getPhotos().stream().map(OfferingPhotoEntity::getStorageKey).toList();
		offeringService.deleteOne(offering);
		photoKeys.forEach(s3Service::deleteQuietly);
	}

	public OfferingPhotoEntity addPhoto(UUID id, MultipartFile file) {
		OfferingEntity offering = offeringService.findById(id);
		photoService.checkLimitNotReached(id);
		return s3Service.uploadPhoto(file, PHOTO_FOLDER.formatted(id), key -> photoService.saveOne(offering, key));
	}

	public void deletePhoto(UUID id, UUID photoId) {
		OfferingPhotoEntity photo = photoService.findByIdAndOfferingId(photoId, id);
		photoService.deleteOne(photo);
		s3Service.deleteQuietly(photo.getStorageKey());
	}

	private CategoryEntity findCategoryIfSet(UUID categoryId) {
		return categoryId == null ? null : categoryService.findById(categoryId);
	}

}
