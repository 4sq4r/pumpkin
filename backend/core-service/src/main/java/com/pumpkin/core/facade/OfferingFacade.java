package com.pumpkin.core.facade;

import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public interface OfferingFacade {

	OfferingDTO saveOne(OfferingDTO dto);

	OfferingDTO updateOne(UUID id, OfferingDTO dto);

	OfferingDTO findOne(UUID id);

	List<OfferingDTO> findAll(UUID categoryId);

	void deleteOne(UUID id);

	PhotoDTO addPhoto(UUID id, MultipartFile file);

	void deletePhoto(UUID id, UUID photoId);

}
