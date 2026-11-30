package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.WebSecurityTestConfiguration;
import com.pumpkin.core.facade.OfferingFacade;
import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import java.math.BigDecimal;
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

@WebMvcTest(OfferingController.class)
@Import(WebSecurityTestConfiguration.class)
@WithMockUser
class OfferingControllerTest {

	private static final UUID ID = UUID.randomUUID();
	private static final UUID CATEGORY_ID = UUID.randomUUID();
	private static final UUID PHOTO_ID = UUID.randomUUID();
	private static final String OFFERING_JSON = """
			{"categoryId": "%s", "name": "Gel manicure", "description": "Long lasting", "price": 1500.50}
			""".formatted(CATEGORY_ID);

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private OfferingFacade facade;

	@Test
	void createsOffering() {
		when(facade.saveOne(any())).thenReturn(offering());

		assertThat(mvc.post().uri("/api/offerings").contentType(MediaType.APPLICATION_JSON).content(OFFERING_JSON))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.id")
			.isEqualTo(ID.toString());

		ArgumentCaptor<OfferingDTO> request = ArgumentCaptor.forClass(OfferingDTO.class);
		verify(facade).saveOne(request.capture());
		assertThat(request.getValue().getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(request.getValue().getName()).isEqualTo("Gel manicure");
		assertThat(request.getValue().getPrice()).isEqualByComparingTo("1500.50");
	}

	@Test
	void rejectsOfferingWithInvalidFields() {
		String invalid = """
				{"name": " ", "price": -1}
				""";

		assertThat(mvc.post().uri("/api/offerings").contentType(MediaType.APPLICATION_JSON).content(invalid))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields")
			.asMap()
			.containsOnlyKeys("name", "price");
		verifyNoInteractions(facade);
	}

	@Test
	void rejectsPriceWithMoreThanTwoDecimalPlaces() {
		String invalid = """
				{"categoryId": "%s", "name": "Gel manicure", "price": 10.123}
				""".formatted(CATEGORY_ID);

		assertThat(mvc.post().uri("/api/offerings").contentType(MediaType.APPLICATION_JSON).content(invalid))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields.price")
			.isNotNull();
	}

	@Test
	void returnsOfferingsOfCategory() {
		when(facade.findAll(CATEGORY_ID)).thenReturn(List.of(offering()));

		assertThat(mvc.get().uri("/api/offerings").param("categoryId", CATEGORY_ID.toString()))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$[0].name")
			.isEqualTo("Gel manicure");
	}

	@Test
	void returnsAllOfferingsWithoutFilter() {
		when(facade.findAll(null)).thenReturn(List.of());

		assertThat(mvc.get().uri("/api/offerings")).hasStatus(HttpStatus.OK);
		verify(facade).findAll(null);
	}

	@Test
	void returnsOffering() {
		when(facade.findOne(ID)).thenReturn(offering());

		assertThat(mvc.get().uri("/api/offerings/{id}", ID))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.price")
			.isEqualTo(1500.50);
	}

	@Test
	void updatesOffering() {
		when(facade.updateOne(eq(ID), any())).thenReturn(offering());

		assertThat(mvc.put().uri("/api/offerings/{id}", ID).contentType(MediaType.APPLICATION_JSON).content(OFFERING_JSON))
			.hasStatus(HttpStatus.OK);
	}

	@Test
	void deletesOffering() {
		assertThat(mvc.delete().uri("/api/offerings/{id}", ID)).hasStatus(HttpStatus.NO_CONTENT);

		verify(facade).deleteOne(ID);
	}

	@Test
	void addsPhoto() {
		PhotoDTO photo = new PhotoDTO();
		photo.setId(PHOTO_ID);
		photo.setUrl("http://media/offerings/photo.png");
		when(facade.addPhoto(eq(ID), any())).thenReturn(photo);
		MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", TestPhotos.PNG);

		assertThat(mvc.post().uri("/api/offerings/{id}/photos", ID).multipart().file(file))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.url")
			.isEqualTo("http://media/offerings/photo.png");
	}

	@Test
	void deletesPhoto() {
		assertThat(mvc.delete().uri("/api/offerings/{id}/photos/{photoId}", ID, PHOTO_ID))
			.hasStatus(HttpStatus.NO_CONTENT);

		verify(facade).deletePhoto(ID, PHOTO_ID);
	}

	@Test
	@WithAnonymousUser
	void letsAnonymousUserReadOfferings() {
		when(facade.findAll(null)).thenReturn(List.of(offering()));

		assertThat(mvc.get().uri("/api/offerings")).hasStatus(HttpStatus.OK);
	}

	@Test
	@WithAnonymousUser
	void rejectsAnonymousChanges() {
		assertThat(mvc.post().uri("/api/offerings").contentType(MediaType.APPLICATION_JSON).content(OFFERING_JSON))
			.hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(mvc.put().uri("/api/offerings/{id}", ID).contentType(MediaType.APPLICATION_JSON).content(OFFERING_JSON))
			.hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(mvc.delete().uri("/api/offerings/{id}", ID)).hasStatus(HttpStatus.UNAUTHORIZED);
		verifyNoInteractions(facade);
	}

	private static OfferingDTO offering() {
		OfferingDTO dto = new OfferingDTO();
		dto.setId(ID);
		dto.setCategoryId(CATEGORY_ID);
		dto.setName("Gel manicure");
		dto.setPrice(new BigDecimal("1500.50"));
		return dto;
	}

}
