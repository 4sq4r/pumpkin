package com.pumpkin.core.facade.implementation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.mapper.CategoryMapper;
import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.model.entity.CategoryEntity;
import com.pumpkin.core.processor.CategoryProcessor;
import com.pumpkin.core.service.CategoryService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class DefaultCategoryFacadeTest {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	private CategoryMapper mapper;

	@Mock
	private CategoryService service;

	@Mock
	private CategoryProcessor processor;

	@InjectMocks
	private DefaultCategoryFacade facade;

	private final CategoryEntity entity = new CategoryEntity();
	private final CategoryDTO dto = request();

	@Test
	void savesCategoryFromRequest() {
		when(processor.saveOne("Manicure", "Nail care", List.of())).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.saveOne(dto)).isSameAs(dto);
	}

	@Test
	void updatesCategoryFromRequest() {
		when(service.updateOne(ID, "Manicure", "Nail care")).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.updateOne(ID, dto)).isSameAs(dto);
	}

	@Test
	void findsCategory() {
		when(service.findById(ID)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.findOne(ID)).isSameAs(dto);
	}

	@Test
	void findsAllCategories() {
		when(service.findAll()).thenReturn(List.of(entity));
		when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));

		assertThat(facade.findAll()).containsExactly(dto);
	}

	@Test
	void deletesCategory() {
		facade.deleteOne(ID);

		verify(processor).deleteOne(ID);
	}

	@Test
	void uploadsPhoto() {
		MockMultipartFile file = new MockMultipartFile("file", new byte[] {1});
		when(processor.uploadPhoto(ID, file)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(dto);

		assertThat(facade.uploadPhoto(ID, file)).isSameAs(dto);
	}

	@Test
	void deletesPhoto() {
		facade.deletePhoto(ID);

		verify(processor).deletePhoto(ID);
	}

	private static CategoryDTO request() {
		CategoryDTO request = new CategoryDTO();
		request.setName("Manicure");
		request.setDescription("Nail care");
		return request;
	}

}
