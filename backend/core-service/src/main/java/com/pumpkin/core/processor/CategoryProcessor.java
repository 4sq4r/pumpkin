package com.pumpkin.core.processor;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.service.CategoryService;
import com.pumpkin.core.service.OfferingService;
import com.pumpkin.core.service.S3Service;
import com.pumpkin.core.util.ErrorMessageSource;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class CategoryProcessor {

	private static final String PHOTO_FOLDER = "categories/%s";

	private final CategoryService categoryService;
	private final OfferingService offeringService;
	private final S3Service s3Service;

	@Transactional(rollbackFor = Exception.class)
	public CategoryEntity saveOne(String name, String description, List<UUID> offeringIds) {
		CategoryEntity category = categoryService.saveOne(name, description);
		if (!CollectionUtils.isEmpty(offeringIds)) {
			offeringService.assignCategory(offeringIds, category);
		}
		return category;
	}

	public void deleteOne(UUID id) {
		CategoryEntity category = categoryService.findById(id);
		if (offeringService.existsByCategoryId(id)) {
			throw new CustomException(HttpStatus.CONFLICT, ErrorMessageSource.CATEGORY_HAS_OFFERINGS.getText(id));
		}
		categoryService.deleteOne(category);
		deletePhotoIfPresent(category.getPhotoKey());
	}

	public CategoryEntity uploadPhoto(UUID id, MultipartFile file) {
		CategoryEntity category = categoryService.findById(id);
		String previousPhotoKey = category.getPhotoKey();
		CategoryEntity updated = s3Service.uploadPhoto(file, PHOTO_FOLDER.formatted(id),
				key -> categoryService.updatePhotoKey(category, key));
		deletePhotoIfPresent(previousPhotoKey);
		return updated;
	}

	public void deletePhoto(UUID id) {
		CategoryEntity category = categoryService.findById(id);
		String previousPhotoKey = category.getPhotoKey();
		categoryService.updatePhotoKey(category, null);
		deletePhotoIfPresent(previousPhotoKey);
	}

	private void deletePhotoIfPresent(String photoKey) {
		if (photoKey != null) {
			s3Service.deleteQuietly(photoKey);
		}
	}

}
