package com.pumpkin.core.controller;

import com.pumpkin.core.facade.CategoryFacade;
import com.pumpkin.core.model.dto.CategoryDTO;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryFacade facade;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CategoryDTO saveOne(@RequestBody @Valid CategoryDTO dto) {
		return facade.saveOne(dto);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<CategoryDTO> getAll() {
		return facade.findAll();
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public CategoryDTO getOne(@PathVariable UUID id) {
		return facade.findOne(id);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public CategoryDTO updateOne(@PathVariable UUID id, @RequestBody @Valid CategoryDTO dto) {
		return facade.updateOne(id, dto);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteOne(@PathVariable UUID id) {
		facade.deleteOne(id);
	}

	@PutMapping(path = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.OK)
	public CategoryDTO uploadPhoto(@PathVariable UUID id, @RequestPart("file") MultipartFile file) {
		return facade.uploadPhoto(id, file);
	}

	@DeleteMapping("/{id}/photo")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePhoto(@PathVariable UUID id) {
		facade.deletePhoto(id);
	}

}
