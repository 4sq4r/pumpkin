package com.pumpkin.core.facade.implementation;

import com.pumpkin.core.facade.OfferingFacade;
import com.pumpkin.core.mapper.OfferingMapper;
import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import com.pumpkin.core.processor.OfferingProcessor;
import com.pumpkin.core.service.OfferingService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class DefaultOfferingFacade implements OfferingFacade {

	private final OfferingMapper mapper;
	private final OfferingService service;
	private final OfferingProcessor processor;

	@Override
	public OfferingDTO saveOne(OfferingDTO dto) {
		return mapper.toDTO(processor.saveOne(dto.getCategoryId(), dto.getName(), dto.getDescription(), dto.getPrice()));
	}

	@Override
	public OfferingDTO updateOne(UUID id, OfferingDTO dto) {
		return mapper.toDTO(
				processor.updateOne(id, dto.getCategoryId(), dto.getName(), dto.getDescription(), dto.getPrice()));
	}

	@Override
	public OfferingDTO findOne(UUID id) {
		return mapper.toDTO(service.findById(id));
	}

	@Override
	public List<OfferingDTO> findAll(UUID categoryId) {
		return mapper.toDTOs(service.findAll(categoryId));
	}

	@Override
	public void deleteOne(UUID id) {
		processor.deleteOne(id);
	}

	@Override
	public PhotoDTO addPhoto(UUID id, MultipartFile file) {
		return mapper.toDTO(processor.addPhoto(id, file));
	}

	@Override
	public void deletePhoto(UUID id, UUID photoId) {
		processor.deletePhoto(id, photoId);
	}

}
