package com.pumpkin.core.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pumpkin.core.model.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends BaseDTO {

	@NotBlank(message = "Name must not be empty.")
	@Size(max = 100, message = "Name must be at most 100 characters.")
	private String name;

	@NotBlank(message = "Email must not be empty.")
	@Email(message = "Email is invalid.")
	@Size(max = 254, message = "Email must be at most 254 characters.")
	private String email;

	@Pattern(regexp = "^\\+?[0-9 ()-]{5,30}$", message = "Phone is invalid.")
	private String phone;

	@NotBlank(message = "Password must not be empty.")
	@Size(min = 8, max = 72, message = "Password must be from 8 to 72 characters.")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@ToString.Exclude
	private String password;

	@NotNull(message = "Role must be set.")
	private UserRole role;

}
