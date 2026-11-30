package com.pumpkin.core.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryDTO extends BaseDTO {

	@NotBlank(message = "Category name must not be empty.")
	@Size(max = 100, message = "Category name must be at most 100 characters.")
	private String name;

	@Size(max = 2000, message = "Category description must be at most 2000 characters.")
	private String description;

	private String photoUrl;

	private List<UUID> offeringIds = List.of();

}
