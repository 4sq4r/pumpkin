package com.pumpkin.core.model.dto;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponseDTO {

	private LocalDateTime dateTime;
	private int code;
	private String message;
	private Map<String, String> invalidFields;

}
