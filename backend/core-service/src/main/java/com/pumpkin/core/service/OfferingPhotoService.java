package com.pumpkin.core.service;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import com.pumpkin.core.repository.OfferingPhotoRepository;
import com.pumpkin.core.util.ErrorMessageSource;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OfferingPhotoService {

	public static final int MAX_PHOTOS_PER_OFFERING = 10;

	private final OfferingPhotoRepository repository;

	public void checkLimitNotReached(UUID offeringId) {
		if (repository.countByOfferingId(offeringId) >= MAX_PHOTOS_PER_OFFERING) {
			throw new CustomException(HttpStatus.BAD_REQUEST,
					ErrorMessageSource.PHOTO_LIMIT_REACHED.getText(MAX_PHOTOS_PER_OFFERING));
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public OfferingPhotoEntity saveOne(OfferingEntity offering, String storageKey) {
		OfferingPhotoEntity entity = new OfferingPhotoEntity();
		entity.setOffering(offering);
		entity.setStorageKey(storageKey);
		return repository.save(entity);
	}

	public OfferingPhotoEntity findByIdAndOfferingId(UUID id, UUID offeringId) {
		return repository.findByIdAndOfferingId(id, offeringId)
			.orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, ErrorMessageSource.PHOTO_NOT_FOUND.getText(id)));
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteOne(OfferingPhotoEntity entity) {
		repository.delete(entity);
	}

}
