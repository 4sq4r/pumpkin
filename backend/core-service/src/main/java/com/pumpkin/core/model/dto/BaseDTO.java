package com.pumpkin.core.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
public abstract class BaseDTO {

	private UUID id;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
