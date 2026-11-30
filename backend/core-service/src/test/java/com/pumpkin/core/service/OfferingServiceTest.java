package com.pumpkin.core.service;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.repository.OfferingRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class OfferingServiceTest {

	private static final UUID ID = UUID.randomUUID();
	private static final UUID CATEGORY_ID = UUID.randomUUID();

	@Mock
	private OfferingRepository repository;

	@InjectMocks
	private OfferingService service;

	private final CategoryEntity category = new CategoryEntity();

	@Test
	void savesOfferingWithTrimmedTextAndPriceInTwoDecimalPlaces() {
		when(repository.save(any(OfferingEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		OfferingEntity saved = service.saveOne(category, " Gel manicure ", " Long lasting ", new BigDecimal("1500"));

		assertThat(saved.getCategory()).isSameAs(category);
		assertThat(saved.getName()).isEqualTo("Gel manicure");
		assertThat(saved.getDescription()).isEqualTo("Long lasting");
		assertThat(saved.getPrice()).isEqualTo(new BigDecimal("1500.00"));
	}

	@Test
	void updatesOffering() {
		OfferingEntity existing = offering();
		when(repository.findWithPhotosById(ID)).thenReturn(Optional.of(existing));
		when(repository.save(existing)).thenReturn(existing);

		OfferingEntity updated = service.updateOne(ID, category, "Pedicure", " ", new BigDecimal("2000.5"));

		assertThat(updated.getCategory()).isSameAs(category);
		assertThat(updated.getName()).isEqualTo("Pedicure");
		assertThat(updated.getDescription()).isNull();
		assertThat(updated.getPrice()).isEqualTo(new BigDecimal("2000.50"));
	}

	@Test
	void assignsCategoryToOfferings() {
		OfferingEntity first = offering();
		OfferingEntity second = offering();
		second.setId(UUID.randomUUID());
		List<UUID> ids = List.of(first.getId(), second.getId(), first.getId());
		when(repository.findAllById(Set.copyOf(ids))).thenReturn(List.of(first, second));
		when(repository.saveAll(List.of(first, second))).thenReturn(List.of(first, second));

		assertThat(service.assignCategory(ids, category)).containsExactly(first, second);
		assertThat(first.getCategory()).isSameAs(category);
		assertThat(second.getCategory()).isSameAs(category);
	}

	@Test
	void reportsOfferingsMissingFromAssignment() {
		UUID missingId = UUID.randomUUID();
		when(repository.findAllById(Set.of(ID, missingId))).thenReturn(List.of(offering()));

		assertThatThrownBy(() -> service.assignCategory(List.of(ID, missingId), category))
			.hasMessage("Services not found: [" + missingId + "]");
		verify(repository, never()).saveAll(any());
	}

	@Test
	void reportsMissingOffering() {
		when(repository.findWithPhotosById(ID)).thenReturn(Optional.empty());

		assertFailsWithStatus(() -> service.findById(ID), HttpStatus.NOT_FOUND);
	}

	@Test
	void listsAllOfferingsWithoutCategoryFilter() {
		List<OfferingEntity> offerings = List.of(offering());
		when(repository.findAllByOrderByNameAsc()).thenReturn(offerings);

		assertThat(service.findAll(null)).isEqualTo(offerings);
	}

	@Test
	void listsOfferingsOfCategory() {
		List<OfferingEntity> offerings = List.of(offering());
		when(repository.findAllByCategoryIdOrderByNameAsc(CATEGORY_ID)).thenReturn(offerings);

		assertThat(service.findAll(CATEGORY_ID)).isEqualTo(offerings);
	}

	@Test
	void tellsWhetherCategoryHasOfferings() {
		when(repository.existsByCategoryId(CATEGORY_ID)).thenReturn(true);

		assertThat(service.existsByCategoryId(CATEGORY_ID)).isTrue();
	}

	@Test
	void deletesOffering() {
		OfferingEntity existing = offering();

		service.deleteOne(existing);

		verify(repository).delete(existing);
	}

	private static OfferingEntity offering() {
		OfferingEntity entity = new OfferingEntity();
		entity.setId(ID);
		entity.setName("Gel manicure");
		entity.setPrice(new BigDecimal("1500.00"));
		return entity;
	}

}
