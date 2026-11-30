package com.pumpkin.core.controller;

import com.pumpkin.core.facade.UserFacade;
import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.LoginDTO;
import com.pumpkin.core.model.dto.UserDTO;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserFacade facade;

	@PostMapping("/registration")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthenticationDTO register(@RequestBody @Valid UserDTO dto) {
		return facade.register(dto);
	}

	@PostMapping("/login")
	@ResponseStatus(HttpStatus.OK)
	public AuthenticationDTO login(@RequestBody @Valid LoginDTO dto) {
		return facade.login(dto);
	}

	@GetMapping("/me")
	@ResponseStatus(HttpStatus.OK)
	public UserDTO getCurrent(@AuthenticationPrincipal Jwt principal) {
		return facade.findOne(UUID.fromString(principal.getSubject()));
	}

}
