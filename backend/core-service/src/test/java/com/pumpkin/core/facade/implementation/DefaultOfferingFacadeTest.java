package com.pumpkin.core.facade.implementation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.mapper.OfferingMapper;
import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import com.pumpkin.core.model.entity.OfferingEntity;
import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import com.pumpkin.core.processor.OfferingProcessor;
import com.pumpkin.core.service.OfferingService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class DefaultOfferingFacadeTest {

	private static final UUID ID = UUID.randomUUID();
	private static final UUID CATEGORY_ID = UUID.randomUUID();
	private static final BigDecimal PRICE = new BigDecimal("1500.00");

	@Mock
	private OfferingMapper mapper;

	@Mock
	private OfferingService service;

	@Mock
	private OfferingProcessor processor;

	@InjectMocks
	private DefaultOfferingFacade facade;

	private final OfferingEntity entity = new OfferingEntity();
	private final OfferingDTO dto = request();

	@Test
	void savesOfferingFromRequest() {
		when(processor.saveOne(CATEGORY_ID, "Gel manicure", "Long lasting", PRICE)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.saveOne(dto)).isSameAs(dto);
	}

	@Test
	void updatesOfferingFromRequest() {
		when(processor.updateOne(ID, CATEGORY_ID, "Gel manicure", "Long lasting", PRICE)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.updateOne(ID, dto)).isSameAs(dto);
	}

	@Test
	void findsOffering() {
		when(service.findById(ID)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.findOne(ID)).isSameAs(dto);
	}

	@Test
	void findsOfferingsOfCategory() {
		when(service.findAll(CATEGORY_ID)).thenReturn(List.of(entity));
		when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));

		assertThat(facade.findAll(CATEGORY_ID)).containsExactly(dto);
	}

	@Test
	void deletesOffering() {
		facade.deleteOne(ID);

		verify(processor).deleteOne(ID);
	}

	@Test
	void addsPhoto() {
		MockMultipartFile file = new MockMultipartFile("file", new byte[] {1});
		OfferingPhotoEntity photo = new OfferingPhotoEntity();
		PhotoDTO photoDTO = new PhotoDTO();
		when(processor.addPhoto(ID, file)).thenReturn(photo);
		when(mapper.toDTO(photo)).thenReturn(photoDTO);

		assertThat(facade.addPhoto(ID, file)).isSameAs(photoDTO);
	}

	@Test
	void deletesPhoto() {
		UUID photoId = UUID.randomUUID();

		facade.deletePhoto(ID, photoId);

		verify(processor).deletePhoto(ID, photoId);
	}

	private static OfferingDTO request() {
		OfferingDTO request = new OfferingDTO();
		request.setCategoryId(CATEGORY_ID);
		request.setName("Gel manicure");
		request.setDescription("Long lasting");
		request.setPrice(PRICE);
		return request;
	}

}
