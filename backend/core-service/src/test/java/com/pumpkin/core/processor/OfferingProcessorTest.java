package com.pumpkin.core.processor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import com.pumpkin.core.service.CategoryService;
import com.pumpkin.core.service.OfferingPhotoService;
import com.pumpkin.core.service.OfferingService;
import com.pumpkin.core.service.S3Service;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class OfferingProcessorTest {

	private static final UUID ID = UUID.randomUUID();
	private static final UUID CATEGORY_ID = UUID.randomUUID();
	private static final UUID PHOTO_ID = UUID.randomUUID();
	private static final BigDecimal PRICE = new BigDecimal("1500");

	@Mock
	private OfferingService offeringService;

	@Mock
	private CategoryService categoryService;

	@Mock
	private OfferingPhotoService photoService;

	@Mock
	private S3Service s3Service;

	@InjectMocks
	private OfferingProcessor processor;

	private final CategoryEntity category = new CategoryEntity();
	private final OfferingEntity offering = new OfferingEntity();

	@Test
	void savesOfferingInExistingCategory() {
		when(categoryService.findById(CATEGORY_ID)).thenReturn(category);
		when(offeringService.saveOne(category, "Gel manicure", null, PRICE)).thenReturn(offering);

		assertThat(processor.saveOne(CATEGORY_ID, "Gel manicure", null, PRICE)).isSameAs(offering);
	}

	@Test
	void savesOfferingWithoutCategory() {
		when(offeringService.saveOne(null, "Gel manicure", null, PRICE)).thenReturn(offering);

		assertThat(processor.saveOne(null, "Gel manicure", null, PRICE)).isSameAs(offering);
		verifyNoInteractions(categoryService);
	}

	@Test
	void removesCategoryFromOfferingOnUpdate() {
		when(offeringService.updateOne(ID, null, "Pedicure", null, PRICE)).thenReturn(offering);

		assertThat(processor.updateOne(ID, null, "Pedicure", null, PRICE)).isSameAs(offering);
		verifyNoInteractions(categoryService);
	}

	@Test
	void doesNotSaveOfferingInUnknownCategory() {
		when(categoryService.findById(CATEGORY_ID)).thenThrow(new CustomException(HttpStatus.NOT_FOUND, "not found"));

		assertThatThrownBy(() -> processor.saveOne(CATEGORY_ID, "Gel manicure", null, PRICE))
			.isInstanceOf(CustomException.class);
		verifyNoInteractions(offeringService);
	}

	@Test
	void updatesOfferingWithCategory() {
		when(categoryService.findById(CATEGORY_ID)).thenReturn(category);
		when(offeringService.updateOne(ID, category, "Pedicure", null, PRICE)).thenReturn(offering);

		assertThat(processor.updateOne(ID, CATEGORY_ID, "Pedicure", null, PRICE)).isSameAs(offering);
	}

	@Test
	void deletesOfferingAndItsPhotos() {
		offering.getPhotos().add(photo());
		when(offeringService.findById(ID)).thenReturn(offering);

		processor.deleteOne(ID);

		verify(offeringService).deleteOne(offering);
		verify(s3Service).deleteQuietly("offerings/photo.png");
	}

	@Test
	void addsPhotoToOffering() {
		OfferingPhotoEntity photo = photo();
		MockMultipartFile file = new MockMultipartFile("file", new byte[] {1});
		when(offeringService.findById(ID)).thenReturn(offering);
		when(photoService.saveOne(offering, "offerings/new.png")).thenReturn(photo);
		when(s3Service.uploadPhoto(eq(file), eq("offerings/" + ID), any())).thenAnswer(
				invocation -> invocation.<Function<String, OfferingPhotoEntity>>getArgument(2).apply("offerings/new.png"));

		assertThat(processor.addPhoto(ID, file)).isSameAs(photo);
	}

	@Test
	void doesNotUploadPhotoAboveLimit() {
		when(offeringService.findById(ID)).thenReturn(offering);
		doThrow(new CustomException(HttpStatus.BAD_REQUEST, "limit")).when(photoService).checkLimitNotReached(ID);

		assertThatThrownBy(() -> processor.addPhoto(ID, new MockMultipartFile("file", new byte[] {1})))
			.isInstanceOf(CustomException.class);
		verifyNoInteractions(s3Service);
	}

	@Test
	void deletesPhotoAndItsFile() {
		OfferingPhotoEntity photo = photo();
		when(photoService.findByIdAndOfferingId(PHOTO_ID, ID)).thenReturn(photo);

		processor.deletePhoto(ID, PHOTO_ID);

		verify(photoService).deleteOne(photo);
		verify(s3Service).deleteQuietly("offerings/photo.png");
	}

	private OfferingPhotoEntity photo() {
		OfferingPhotoEntity photo = new OfferingPhotoEntity();
		photo.setId(PHOTO_ID);
		photo.setOffering(offering);
		photo.setStorageKey("offerings/photo.png");
		return photo;
	}

}
