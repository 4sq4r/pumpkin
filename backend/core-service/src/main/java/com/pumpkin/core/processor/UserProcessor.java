package com.pumpkin.core.processor;

import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.model.value.AuthenticatedUser;
import com.pumpkin.core.service.TokenService;
import com.pumpkin.core.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserProcessor {

	private final UserService userService;
	private final TokenService tokenService;

	public AuthenticatedUser register(String name, String email, String phone, String password, UserRole role) {
		return withToken(userService.register(name, email, phone, password, role));
	}

	public AuthenticatedUser login(String email, String password) {
		return withToken(userService.authenticate(email, password));
	}

	private AuthenticatedUser withToken(UserEntity user) {
		return new AuthenticatedUser(user, tokenService.issue(user.getId(), user.getRole()));
	}

}
