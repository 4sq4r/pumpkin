package com.pumpkin.core.service;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.repository.CategoryRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	private CategoryRepository repository;

	@InjectMocks
	private CategoryService service;

	@Test
	void savesCategoryWithTrimmedText() {
		when(repository.save(any(CategoryEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		CategoryEntity saved = service.saveOne("  Manicure ", "  Nail care ");

		assertThat(saved.getName()).isEqualTo("Manicure");
		assertThat(saved.getDescription()).isEqualTo("Nail care");
	}

	@Test
	void savesBlankDescriptionAsMissing() {
		when(repository.save(any(CategoryEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		assertThat(service.saveOne("Manicure", "  ").getDescription()).isNull();
	}

	@Test
	void rejectsDuplicateName() {
		when(repository.existsByNameIgnoreCase("Manicure")).thenReturn(true);

		assertFailsWithStatus(() -> service.saveOne("Manicure", null), HttpStatus.CONFLICT);
		verify(repository, never()).save(any());
	}

	@Test
	void updatesCategory() {
		CategoryEntity existing = category();
		when(repository.findById(ID)).thenReturn(Optional.of(existing));
		when(repository.save(existing)).thenReturn(existing);

		CategoryEntity updated = service.updateOne(ID, "Hair", "Cuts");

		assertThat(updated.getName()).isEqualTo("Hair");
		assertThat(updated.getDescription()).isEqualTo("Cuts");
	}

	@Test
	void rejectsUpdateToNameOfAnotherCategory() {
		when(repository.findById(ID)).thenReturn(Optional.of(category()));
		when(repository.existsByNameIgnoreCaseAndIdNot("Hair", ID)).thenReturn(true);

		assertFailsWithStatus(() -> service.updateOne(ID, "Hair", null), HttpStatus.CONFLICT);
		verify(repository, never()).save(any());
	}

	@Test
	void updatesPhotoKey() {
		CategoryEntity existing = category();
		when(repository.save(existing)).thenReturn(existing);

		assertThat(service.updatePhotoKey(existing, "categories/new.png").getPhotoKey())
			.isEqualTo("categories/new.png");
	}

	@Test
	void reportsMissingCategory() {
		when(repository.findById(ID)).thenReturn(Optional.empty());

		assertFailsWithStatus(() -> service.findById(ID), HttpStatus.NOT_FOUND);
	}

	@Test
	void returnsCategoriesSortedByRepository() {
		List<CategoryEntity> categories = List.of(category());
		when(repository.findAllByOrderByNameAsc()).thenReturn(categories);

		assertThat(service.findAll()).isEqualTo(categories);
	}

	@Test
	void deletesCategory() {
		CategoryEntity existing = category();

		service.deleteOne(existing);

		verify(repository).delete(existing);
	}

	private static CategoryEntity category() {
		CategoryEntity entity = new CategoryEntity();
		entity.setId(ID);
		entity.setName("Manicure");
		return entity;
	}

}
