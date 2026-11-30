package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.WebSecurityTestConfiguration;
import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.facade.CategoryFacade;
import com.pumpkin.core.model.dto.CategoryDTO;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.multipart.MultipartFile;

@WebMvcTest(CategoryController.class)
@Import(WebSecurityTestConfiguration.class)
@WithMockUser
class CategoryControllerTest {

	private static final UUID ID = UUID.randomUUID();
	private static final String CATEGORY_JSON = """
			{"name": "Manicure", "description": "Nail care"}
			""";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private CategoryFacade facade;

	@Test
	void createsCategory() {
		when(facade.saveOne(any())).thenReturn(category());

		assertThat(mvc.post().uri("/api/categories").contentType(MediaType.APPLICATION_JSON).content(CATEGORY_JSON))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.id")
			.isEqualTo(ID.toString());

		ArgumentCaptor<CategoryDTO> request = ArgumentCaptor.forClass(CategoryDTO.class);
		verify(facade).saveOne(request.capture());
		assertThat(request.getValue().getName()).isEqualTo("Manicure");
		assertThat(request.getValue().getDescription()).isEqualTo("Nail care");
	}

	@Test
	void passesChosenOfferingsToFacade() {
		UUID offeringId = UUID.randomUUID();
		when(facade.saveOne(any())).thenReturn(category());
		String request = """
				{"name": "Manicure", "offeringIds": ["%s"]}
				""".formatted(offeringId);

		assertThat(mvc.post().uri("/api/categories").contentType(MediaType.APPLICATION_JSON).content(request))
			.hasStatus(HttpStatus.CREATED);

		ArgumentCaptor<CategoryDTO> captured = ArgumentCaptor.forClass(CategoryDTO.class);
		verify(facade).saveOne(captured.capture());
		assertThat(captured.getValue().getOfferingIds()).containsExactly(offeringId);
	}

	@Test
	void rejectsCategoryWithoutName() {
		assertThat(mvc.post().uri("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{}"))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields.name")
			.isEqualTo("Category name must not be empty.");
		verifyNoInteractions(facade);
	}

	@Test
	void returnsAllCategories() {
		when(facade.findAll()).thenReturn(List.of(category()));

		assertThat(mvc.get().uri("/api/categories"))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$[0].name")
			.isEqualTo("Manicure");
	}

	@Test
	void returnsCategory() {
		when(facade.findOne(ID)).thenReturn(category());

		assertThat(mvc.get().uri("/api/categories/{id}", ID))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.photoUrl")
			.isEqualTo("http://media/categories/photo.png");
	}

	@Test
	void returnsErrorFromFacade() {
		when(facade.findOne(ID)).thenThrow(new CustomException(HttpStatus.NOT_FOUND, "Category not found: " + ID));

		assertThat(mvc.get().uri("/api/categories/{id}", ID))
			.hasStatus(HttpStatus.NOT_FOUND)
			.bodyJson()
			.extractingPath("$.message")
			.isEqualTo("Category not found: " + ID);
	}

	@Test
	void updatesCategory() {
		when(facade.updateOne(eq(ID), any())).thenReturn(category());

		assertThat(mvc.put().uri("/api/categories/{id}", ID).contentType(MediaType.APPLICATION_JSON).content(CATEGORY_JSON))
			.hasStatus(HttpStatus.OK);
	}

	@Test
	void deletesCategory() {
		assertThat(mvc.delete().uri("/api/categories/{id}", ID)).hasStatus(HttpStatus.NO_CONTENT);

		verify(facade).deleteOne(ID);
	}

	@Test
	void uploadsPhoto() {
		when(facade.uploadPhoto(eq(ID), any())).thenReturn(category());
		MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", TestPhotos.PNG);

		assertThat(mvc.put().uri("/api/categories/{id}/photo", ID).multipart().file(file))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.photoUrl")
			.isEqualTo("http://media/categories/photo.png");

		ArgumentCaptor<MultipartFile> uploaded = ArgumentCaptor.forClass(MultipartFile.class);
		verify(facade).uploadPhoto(eq(ID), uploaded.capture());
		assertThat(uploaded.getValue().getOriginalFilename()).isEqualTo("photo.png");
	}

	@Test
	void rejectsPhotoUploadWithoutFile() {
		assertThat(mvc.put().uri("/api/categories/{id}/photo", ID).multipart()).hasStatus(HttpStatus.BAD_REQUEST);
		verifyNoInteractions(facade);
	}

	@Test
	void deletesPhoto() {
		assertThat(mvc.delete().uri("/api/categories/{id}/photo", ID)).hasStatus(HttpStatus.NO_CONTENT);

		verify(facade).deletePhoto(ID);
	}

	@Test
	@WithAnonymousUser
	void letsAnonymousUserReadCategories() {
		when(facade.findAll()).thenReturn(List.of(category()));

		assertThat(mvc.get().uri("/api/categories")).hasStatus(HttpStatus.OK);
	}

	@Test
	@WithAnonymousUser
	void rejectsAnonymousChanges() {
		assertThat(mvc.post().uri("/api/categories").contentType(MediaType.APPLICATION_JSON).content(CATEGORY_JSON))
			.hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(mvc.put().uri("/api/categories/{id}", ID).contentType(MediaType.APPLICATION_JSON).content(CATEGORY_JSON))
			.hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(mvc.delete().uri("/api/categories/{id}", ID)).hasStatus(HttpStatus.UNAUTHORIZED);
		verifyNoInteractions(facade);
	}

	private static CategoryDTO category() {
		CategoryDTO dto = new CategoryDTO();
		dto.setId(ID);
		dto.setName("Manicure");
		dto.setDescription("Nail care");
		dto.setPhotoUrl("http://media/categories/photo.png");
		return dto;
	}

}
