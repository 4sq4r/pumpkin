package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.AbstractIntegrationTest;
import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;

class OfferingControllerIT extends AbstractIntegrationTest {

	private CategoryDTO category;

	@BeforeEach
	void createCategory() {
		category = createCategory("Manicure");
	}

	@Test
	void createsAndReadsOffering() {
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500.5");

		assertThat(created.getId()).isNotNull();
		assertThat(created.getCategoryId()).isEqualTo(category.getId());
		assertThat(created.getPrice()).isEqualByComparingTo("1500.50");
		assertThat(created.getPhotos()).isEmpty();

		OfferingDTO found = getOffering(created.getId());
		assertThat(found.getName()).isEqualTo("Gel manicure");
		assertThat(found.getDescription()).isEqualTo("Gel manicure description");
		assertThat(found.getPrice()).isEqualByComparingTo("1500.50");
	}

	@Test
	void createsOfferingWithoutCategoryAndAssignsItLater() {
		OfferingDTO created = createOffering(null, "Gel manicure", "1500");
		assertThat(created.getCategoryId()).isNull();

		client.put()
			.uri("/api/offerings/{id}", created.getId())
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(category.getId(), "Gel manicure", "1500"))
			.exchange()
			.expectStatus()
			.isOk();

		assertThat(getOffering(created.getId()).getCategoryId()).isEqualTo(category.getId());
	}

	@Test
	void removesCategoryFromOffering() {
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500");

		client.put()
			.uri("/api/offerings/{id}", created.getId())
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(null, "Gel manicure", "1500"))
			.exchange()
			.expectStatus()
			.isOk();

		assertThat(getOffering(created.getId()).getCategoryId()).isNull();
	}

	@Test
	void listsOfferingsFilteredByCategory() {
		CategoryDTO hair = createCategory("Hair");
		createOffering(category.getId(), "Pedicure", "2000");
		createOffering(category.getId(), "Gel manicure", "1500");
		createOffering(hair.getId(), "Haircut", "3000");

		assertThat(listOfferings("/api/offerings?categoryId=" + category.getId())).extracting(OfferingDTO::getName)
			.containsExactly("Gel manicure", "Pedicure");
		assertThat(listOfferings("/api/offerings")).hasSize(3);
	}

	@Test
	void rejectsInvalidOffering() {
		client.post()
			.uri("/api/offerings")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Gel manicure", "price", -5))
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody()
			.jsonPath("$.invalidFields.price")
			.isEqualTo("Service price must not be negative.");
	}

	@Test
	void rejectsOfferingInUnknownCategory() {
		UUID unknownCategoryId = UUID.randomUUID();

		client.post()
			.uri("/api/offerings")
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(unknownCategoryId, "Gel manicure", "1500"))
			.exchange()
			.expectStatus()
			.isNotFound()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Category not found: " + unknownCategoryId);
	}

	@Test
	void updatesOffering() {
		CategoryDTO hair = createCategory("Hair");
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500");

		client.put()
			.uri("/api/offerings/{id}", created.getId())
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(hair.getId(), "Haircut", "2500.99"))
			.exchange()
			.expectStatus()
			.isOk();

		OfferingDTO found = getOffering(created.getId());
		assertThat(found.getCategoryId()).isEqualTo(hair.getId());
		assertThat(found.getName()).isEqualTo("Haircut");
		assertThat(found.getPrice()).isEqualByComparingTo("2500.99");
	}

	@Test
	void letsAnonymousUserReadButNotChangeOfferings() {
		OfferingDTO offering = createOffering(category.getId(), "Gel manicure", "1500");

		anonymousClient.get().uri("/api/offerings").exchange().expectStatus().isOk();
		anonymousClient.post()
			.uri("/api/offerings")
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(category.getId(), "Pedicure", "2000"))
			.exchange()
			.expectStatus()
			.isUnauthorized();
		anonymousClient.delete()
			.uri("/api/offerings/{id}", offering.getId())
			.exchange()
			.expectStatus()
			.isUnauthorized();

		client.get().uri("/api/offerings/{id}", offering.getId()).exchange().expectStatus().isOk();
	}

	@Test
	void returnsNotFoundForUnknownOffering() {
		client.get().uri("/api/offerings/{id}", UUID.randomUUID()).exchange().expectStatus().isNotFound();
	}

	@Test
	void addsPhotosToOffering() {
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500");

		PhotoDTO first = addPhoto(created.getId());
		PhotoDTO second = addPhoto(created.getId());

		assertThat(download(first.getUrl()).body()).isEqualTo(TestPhotos.PNG);
		assertThat(getOffering(created.getId()).getPhotos()).extracting(PhotoDTO::getId)
			.containsExactly(first.getId(), second.getId());
	}

	@Test
	void deletesPhoto() {
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500");
		PhotoDTO photo = addPhoto(created.getId());

		client.delete()
			.uri("/api/offerings/{id}/photos/{photoId}", created.getId(), photo.getId())
			.exchange()
			.expectStatus()
			.isNoContent();

		assertThat(getOffering(created.getId()).getPhotos()).isEmpty();
		assertThat(isPubliclyAvailable(photo.getUrl())).isFalse();
	}

	@Test
	void returnsNotFoundForPhotoOfAnotherOffering() {
		OfferingDTO first = createOffering(category.getId(), "Gel manicure", "1500");
		OfferingDTO second = createOffering(category.getId(), "Pedicure", "2000");
		PhotoDTO photo = addPhoto(first.getId());

		client.delete()
			.uri("/api/offerings/{id}/photos/{photoId}", second.getId(), photo.getId())
			.exchange()
			.expectStatus()
			.isNotFound();
	}

	@Test
	void deletesOfferingAndItsPhotos() {
		OfferingDTO created = createOffering(category.getId(), "Gel manicure", "1500");
		PhotoDTO photo = addPhoto(created.getId());

		client.delete().uri("/api/offerings/{id}", created.getId()).exchange().expectStatus().isNoContent();

		client.get().uri("/api/offerings/{id}", created.getId()).exchange().expectStatus().isNotFound();
		assertThat(isPubliclyAvailable(photo.getUrl())).isFalse();
	}

	private OfferingDTO getOffering(UUID id) {
		return client.get()
			.uri("/api/offerings/{id}", id)
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(OfferingDTO.class)
			.returnResult()
			.getResponseBody();
	}

	private List<OfferingDTO> listOfferings(String uri) {
		return client.get()
			.uri(uri)
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(new ParameterizedTypeReference<List<OfferingDTO>>() {
			})
			.returnResult()
			.getResponseBody();
	}

	private PhotoDTO addPhoto(UUID offeringId) {
		return client.post()
			.uri("/api/offerings/{id}/photos", offeringId)
			.contentType(MediaType.MULTIPART_FORM_DATA)
			.body(photoForm(TestPhotos.PNG))
			.exchange()
			.expectStatus()
			.isCreated()
			.expectBody(PhotoDTO.class)
			.returnResult()
			.getResponseBody();
	}

}
