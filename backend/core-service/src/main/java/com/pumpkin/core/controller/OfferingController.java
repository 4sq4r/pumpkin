package com.pumpkin.core.controller;

import com.pumpkin.core.facade.OfferingFacade;
import com.pumpkin.core.model.dto.OfferingDTO;
import com.pumpkin.core.model.dto.PhotoDTO;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/offerings")
@RequiredArgsConstructor
public class OfferingController {

	private final OfferingFacade facade;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OfferingDTO saveOne(@RequestBody @Valid OfferingDTO dto) {
		return facade.saveOne(dto);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<OfferingDTO> getAll(@RequestParam(required = false) UUID categoryId) {
		return facade.findAll(categoryId);
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public OfferingDTO getOne(@PathVariable UUID id) {
		return facade.findOne(id);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public OfferingDTO updateOne(@PathVariable UUID id, @RequestBody @Valid OfferingDTO dto) {
		return facade.updateOne(id, dto);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteOne(@PathVariable UUID id) {
		facade.deleteOne(id);
	}

	@PostMapping(path = "/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public PhotoDTO addPhoto(@PathVariable UUID id, @RequestPart("file") MultipartFile file) {
		return facade.addPhoto(id, file);
	}

	@DeleteMapping("/{id}/photos/{photoId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePhoto(@PathVariable UUID id, @PathVariable UUID photoId) {
		facade.deletePhoto(id, photoId);
	}

}
