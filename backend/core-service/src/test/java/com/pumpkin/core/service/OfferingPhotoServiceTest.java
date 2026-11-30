package com.pumpkin.core.service;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import com.pumpkin.core.repository.OfferingPhotoRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class OfferingPhotoServiceTest {

	private static final UUID OFFERING_ID = UUID.randomUUID();
	private static final UUID PHOTO_ID = UUID.randomUUID();

	@Mock
	private OfferingPhotoRepository repository;

	@InjectMocks
	private OfferingPhotoService service;

	@Test
	void allowsPhotoBelowLimit() {
		when(repository.countByOfferingId(OFFERING_ID)).thenReturn(OfferingPhotoService.MAX_PHOTOS_PER_OFFERING - 1L);

		assertThatNoException().isThrownBy(() -> service.checkLimitNotReached(OFFERING_ID));
	}

	@Test
	void rejectsPhotoAtLimit() {
		when(repository.countByOfferingId(OFFERING_ID)).thenReturn((long) OfferingPhotoService.MAX_PHOTOS_PER_OFFERING);

		assertFailsWithStatus(() -> service.checkLimitNotReached(OFFERING_ID), HttpStatus.BAD_REQUEST);
	}

	@Test
	void savesPhotoOfOffering() {
		OfferingEntity offering = new OfferingEntity();
		when(repository.save(any(OfferingPhotoEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		OfferingPhotoEntity saved = service.saveOne(offering, "offerings/photo.png");

		assertThat(saved.getOffering()).isSameAs(offering);
		assertThat(saved.getStorageKey()).isEqualTo("offerings/photo.png");
	}

	@Test
	void findsPhotoOfOffering() {
		OfferingPhotoEntity photo = new OfferingPhotoEntity();
		when(repository.findByIdAndOfferingId(PHOTO_ID, OFFERING_ID)).thenReturn(Optional.of(photo));

		assertThat(service.findByIdAndOfferingId(PHOTO_ID, OFFERING_ID)).isSameAs(photo);
	}

	@Test
	void reportsMissingPhoto() {
		when(repository.findByIdAndOfferingId(PHOTO_ID, OFFERING_ID)).thenReturn(Optional.empty());

		assertFailsWithStatus(() -> service.findByIdAndOfferingId(PHOTO_ID, OFFERING_ID), HttpStatus.NOT_FOUND);
	}

	@Test
	void deletesPhoto() {
		OfferingPhotoEntity photo = new OfferingPhotoEntity();

		service.deleteOne(photo);

		verify(repository).delete(photo);
	}

}
