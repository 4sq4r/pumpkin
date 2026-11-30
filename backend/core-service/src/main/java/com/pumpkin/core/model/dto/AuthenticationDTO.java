package com.pumpkin.core.model.dto;

import lombok.Data;

@Data
public class AuthenticationDTO {

	private String token;

	private UserDTO user;

}
