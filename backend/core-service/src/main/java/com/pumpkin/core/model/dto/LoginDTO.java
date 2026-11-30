package com.pumpkin.core.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
public class LoginDTO {

	@NotBlank(message = "Email must not be empty.")
	private String email;

	@NotBlank(message = "Password must not be empty.")
	@ToString.Exclude
	private String password;

}
