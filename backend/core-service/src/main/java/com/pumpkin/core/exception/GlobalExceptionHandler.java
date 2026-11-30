package com.pumpkin.core.exception;

import com.pumpkin.core.model.dto.ErrorResponseDTO;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> invalidFields = e.getFieldErrors()
			.stream()
			.collect(Collectors.toMap(FieldError::getField,
					fieldError -> Optional.ofNullable(fieldError.getDefaultMessage()).orElse("Invalid value"),
					(first, second) -> first));
		return new ResponseEntity<>(buildErrorResponse(status.value(), "Validation Error", invalidFields), status);
	}

	@ExceptionHandler(CustomException.class)
	public ResponseEntity<ErrorResponseDTO> handleCustomException(CustomException e) {
		return new ResponseEntity<>(buildErrorResponse(e.getHttpStatus().value(), e.getMessage(), null),
				e.getHttpStatus());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponseDTO> handleException(Exception e) {
		log.error("Unhandled exception", e);
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		return new ResponseEntity<>(buildErrorResponse(status.value(), "Internal server error", null), status);
	}

	private static ErrorResponseDTO buildErrorResponse(int code, String message, Map<String, String> invalidFields) {
		return ErrorResponseDTO.builder()
			.dateTime(LocalDateTime.now())
			.code(code)
			.message(message)
			.invalidFields(invalidFields)
			.build();
	}

}
