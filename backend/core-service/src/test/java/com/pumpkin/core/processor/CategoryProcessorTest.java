package com.pumpkin.core.processor;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.service.CategoryService;
import com.pumpkin.core.service.OfferingService;
import com.pumpkin.core.service.S3Service;
import java.util.List;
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
class CategoryProcessorTest {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	private CategoryService categoryService;

	@Mock
	private OfferingService offeringService;

	@Mock
	private S3Service s3Service;

	@InjectMocks
	private CategoryProcessor processor;

	@Test
	void savesCategoryAndAssignsChosenOfferings() {
		CategoryEntity category = category(null);
		List<UUID> offeringIds = List.of(UUID.randomUUID(), UUID.randomUUID());
		when(categoryService.saveOne("Manicure", "Nails")).thenReturn(category);

		assertThat(processor.saveOne("Manicure", "Nails", offeringIds)).isSameAs(category);
		verify(offeringService).assignCategory(offeringIds, category);
	}

	@Test
	void savesCategoryWithoutOfferings() {
		when(categoryService.saveOne("Manicure", null)).thenReturn(category(null));

		processor.saveOne("Manicure", null, List.of());

		verifyNoInteractions(offeringService);
	}

	@Test
	void refusesToDeleteCategoryWithOfferings() {
		when(categoryService.findById(ID)).thenReturn(category("categories/old.png"));
		when(offeringService.existsByCategoryId(ID)).thenReturn(true);

		assertFailsWithStatus(() -> processor.deleteOne(ID), HttpStatus.CONFLICT);
		verify(categoryService, never()).deleteOne(any());
		verify(s3Service, never()).deleteQuietly(anyString());
	}

	@Test
	void deletesCategoryAndItsPhoto() {
		CategoryEntity category = category("categories/old.png");
		when(categoryService.findById(ID)).thenReturn(category);

		processor.deleteOne(ID);

		verify(categoryService).deleteOne(category);
		verify(s3Service).deleteQuietly("categories/old.png");
	}

	@Test
	void deletesCategoryWithoutPhotoWithoutTouchingStorage() {
		when(categoryService.findById(ID)).thenReturn(category(null));

		processor.deleteOne(ID);

		verify(s3Service, never()).deleteQuietly(anyString());
	}

	@Test
	void replacesPhotoAndDeletesPreviousOne() {
		CategoryEntity category = category("categories/old.png");
		CategoryEntity updated = category("categories/new.png");
		MockMultipartFile file = new MockMultipartFile("file", new byte[] {1});
		when(categoryService.findById(ID)).thenReturn(category);
		when(categoryService.updatePhotoKey(category, "categories/new.png")).thenReturn(updated);
		when(s3Service.uploadPhoto(eq(file), eq("categories/" + ID), any())).thenAnswer(
				invocation -> invocation.<Function<String, CategoryEntity>>getArgument(2).apply("categories/new.png"));

		assertThat(processor.uploadPhoto(ID, file)).isSameAs(updated);
		verify(s3Service).deleteQuietly("categories/old.png");
	}

	@Test
	void deletesPhoto() {
		CategoryEntity category = category("categories/old.png");
		when(categoryService.findById(ID)).thenReturn(category);

		processor.deletePhoto(ID);

		verify(categoryService).updatePhotoKey(category, null);
		verify(s3Service).deleteQuietly("categories/old.png");
	}

	private static CategoryEntity category(String photoKey) {
		CategoryEntity entity = new CategoryEntity();
		entity.setId(ID);
		entity.setPhotoKey(photoKey);
		return entity;
	}

}
