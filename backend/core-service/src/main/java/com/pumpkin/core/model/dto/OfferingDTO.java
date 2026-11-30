package com.pumpkin.core.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OfferingDTO extends BaseDTO {

	private UUID categoryId;

	@NotBlank(message = "Service name must not be empty.")
	@Size(max = 150, message = "Service name must be at most 150 characters.")
	private String name;

	@Size(max = 4000, message = "Service description must be at most 4000 characters.")
	private String description;

	@NotNull(message = "Service price must be set.")
	@DecimalMin(value = "0.00", message = "Service price must not be negative.")
	@Digits(integer = 10, fraction = 2, message = "Service price must have at most 10 digits and 2 decimal places.")
	private BigDecimal price;

	private List<PhotoDTO> photos = List.of();

}
