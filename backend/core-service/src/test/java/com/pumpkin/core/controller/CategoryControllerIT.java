package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.AbstractIntegrationTest;
import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.model.dto.OfferingDTO;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;

class CategoryControllerIT extends AbstractIntegrationTest {

	@Test
	void createsAndReadsCategory() {
		CategoryDTO created = createCategory("  Manicure ");

		assertThat(created.getId()).isNotNull();
		assertThat(created.getName()).isEqualTo("Manicure");
		assertThat(created.getDescription()).isEqualTo("Manicure  description");
		assertThat(created.getPhotoUrl()).isNull();
		assertThat(created.getCreatedAt()).isNotNull();

		CategoryDTO found = getCategory(created.getId());
		assertThat(found.getName()).isEqualTo("Manicure");
	}

	@Test
	void createsCategoryWithChosenOfferings() {
		CategoryDTO hair = createCategory("Hair");
		OfferingDTO movedFromHair = createOffering(hair.getId(), "Head massage", "1000");
		OfferingDTO withoutCategory = createOffering(null, "Gel manicure", "1500");
		OfferingDTO untouched = createOffering(hair.getId(), "Haircut", "2000");

		CategoryDTO spa = client.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Spa", "offeringIds", List.of(movedFromHair.getId(), withoutCategory.getId())))
			.exchange()
			.expectStatus()
			.isCreated()
			.expectBody(CategoryDTO.class)
			.returnResult()
			.getResponseBody();

		assertThat(offeringNamesIn(spa.getId())).containsExactly("Gel manicure", "Head massage");
		assertThat(offeringNamesIn(hair.getId())).containsExactly(untouched.getName());
	}

	@Test
	void doesNotCreateCategoryWhenChosenOfferingIsUnknown() {
		UUID unknownOfferingId = UUID.randomUUID();

		client.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Spa", "offeringIds", List.of(unknownOfferingId)))
			.exchange()
			.expectStatus()
			.isNotFound()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Services not found: [" + unknownOfferingId + "]");

		assertThat(listCategories()).isEmpty();
	}

	@Test
	void letsAnonymousUserReadButNotChangeCategories() {
		CategoryDTO hair = createCategory("Hair");

		anonymousClient.get().uri("/api/categories/{id}", hair.getId()).exchange().expectStatus().isOk();
		anonymousClient.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Spa"))
			.exchange()
			.expectStatus()
			.isUnauthorized();
		anonymousClient.delete().uri("/api/categories/{id}", hair.getId()).exchange().expectStatus().isUnauthorized();

		assertThat(listCategories()).extracting(CategoryDTO::getName).containsExactly("Hair");
	}

	@Test
	void listsCategoriesSortedByName() {
		createCategory("Pedicure");
		createCategory("Hair");

		assertThat(listCategories()).extracting(CategoryDTO::getName).containsExactly("Hair", "Pedicure");
	}

	@Test
	void rejectsCategoryWithoutName() {
		client.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("description", "No name"))
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody()
			.jsonPath("$.invalidFields.name")
			.isEqualTo("Category name must not be empty.");
	}

	@Test
	void rejectsDuplicateNameIgnoringCase() {
		createCategory("Manicure");

		client.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "MANICURE"))
			.exchange()
			.expectStatus()
			.isEqualTo(409)
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Category already exists: MANICURE");
	}

	@Test
	void updatesCategory() {
		CategoryDTO created = createCategory("Manicure");

		client.put()
			.uri("/api/categories/{id}", created.getId())
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Nails", "description", "All about nails"))
			.exchange()
			.expectStatus()
			.isOk();

		CategoryDTO found = getCategory(created.getId());
		assertThat(found.getName()).isEqualTo("Nails");
		assertThat(found.getDescription()).isEqualTo("All about nails");
	}

	@Test
	void returnsNotFoundForUnknownCategory() {
		UUID unknownId = UUID.randomUUID();

		client.get()
			.uri("/api/categories/{id}", unknownId)
			.exchange()
			.expectStatus()
			.isNotFound()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Category not found: " + unknownId);
	}

	@Test
	void deletesCategoryAndItsPhoto() {
		CategoryDTO created = createCategory("Manicure");
		String photoUrl = uploadPhoto(created.getId()).getPhotoUrl();

		client.delete().uri("/api/categories/{id}", created.getId()).exchange().expectStatus().isNoContent();

		client.get().uri("/api/categories/{id}", created.getId()).exchange().expectStatus().isNotFound();
		assertThat(isPubliclyAvailable(photoUrl)).isFalse();
	}

	@Test
	void refusesToDeleteCategoryWithOfferings() {
		CategoryDTO created = createCategory("Manicure");
		createOffering(created.getId(), "Gel manicure", "1500");

		client.delete().uri("/api/categories/{id}", created.getId()).exchange().expectStatus().isEqualTo(409);
	}

	@Test
	void uploadsPhotoToPublicStorage() {
		CategoryDTO created = createCategory("Manicure");

		CategoryDTO withPhoto = uploadPhoto(created.getId());

		HttpResponse<byte[]> photo = download(withPhoto.getPhotoUrl());
		assertThat(photo.statusCode()).isEqualTo(200);
		assertThat(photo.body()).isEqualTo(TestPhotos.PNG);
		assertThat(photo.headers().firstValue("Content-Type")).contains("image/png");
		assertThat(getCategory(created.getId()).getPhotoUrl()).isEqualTo(withPhoto.getPhotoUrl());
	}

	@Test
	void replacingPhotoRemovesPreviousOne() {
		CategoryDTO created = createCategory("Manicure");
		String firstUrl = uploadPhoto(created.getId()).getPhotoUrl();

		String secondUrl = uploadPhoto(created.getId()).getPhotoUrl();

		assertThat(secondUrl).isNotEqualTo(firstUrl);
		assertThat(isPubliclyAvailable(firstUrl)).isFalse();
		assertThat(isPubliclyAvailable(secondUrl)).isTrue();
	}

	@Test
	void deletesPhoto() {
		CategoryDTO created = createCategory("Manicure");
		String photoUrl = uploadPhoto(created.getId()).getPhotoUrl();

		client.delete().uri("/api/categories/{id}/photo", created.getId()).exchange().expectStatus().isNoContent();

		assertThat(getCategory(created.getId()).getPhotoUrl()).isNull();
		assertThat(isPubliclyAvailable(photoUrl)).isFalse();
	}

	@Test
	void rejectsFileThatIsNotAnImage() {
		CategoryDTO created = createCategory("Manicure");

		client.put()
			.uri("/api/categories/{id}/photo", created.getId())
			.contentType(MediaType.MULTIPART_FORM_DATA)
			.body(photoForm(TestPhotos.NOT_AN_IMAGE))
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Photo must be a JPEG, PNG or WebP image");

		assertThat(getCategory(created.getId()).getPhotoUrl()).isNull();
	}

	private List<CategoryDTO> listCategories() {
		return client.get()
			.uri("/api/categories")
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(new ParameterizedTypeReference<List<CategoryDTO>>() {
			})
			.returnResult()
			.getResponseBody();
	}

	private List<String> offeringNamesIn(UUID categoryId) {
		return client.get()
			.uri("/api/offerings?categoryId={id}", categoryId)
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(new ParameterizedTypeReference<List<OfferingDTO>>() {
			})
			.returnResult()
			.getResponseBody()
			.stream()
			.map(OfferingDTO::getName)
			.toList();
	}

	private CategoryDTO getCategory(UUID id) {
		return client.get()
			.uri("/api/categories/{id}", id)
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(CategoryDTO.class)
			.returnResult()
			.getResponseBody();
	}

	private CategoryDTO uploadPhoto(UUID id) {
		return client.put()
			.uri("/api/categories/{id}/photo", id)
			.contentType(MediaType.MULTIPART_FORM_DATA)
			.body(photoForm(TestPhotos.PNG))
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(CategoryDTO.class)
			.returnResult()
			.getResponseBody();
	}

}
