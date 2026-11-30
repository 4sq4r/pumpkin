package com.pumpkin.core.processor;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.model.value.AuthenticatedUser;
import com.pumpkin.core.service.TokenService;
import com.pumpkin.core.service.UserService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class UserProcessorTest {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	private UserService userService;

	@Mock
	private TokenService tokenService;

	@InjectMocks
	private UserProcessor processor;

	@Test
	void registersUserAndIssuesToken() {
		UserEntity user = user(UserRole.PROVIDER);
		when(userService.register("Anna", "anna@mail.com", null, "secret-password", UserRole.PROVIDER))
			.thenReturn(user);
		when(tokenService.issue(ID, UserRole.PROVIDER)).thenReturn("token");

		AuthenticatedUser authenticated = processor.register("Anna", "anna@mail.com", null, "secret-password",
				UserRole.PROVIDER);

		assertThat(authenticated.user()).isSameAs(user);
		assertThat(authenticated.token()).isEqualTo("token");
	}

	@Test
	void logsUserInAndIssuesToken() {
		UserEntity user = user(UserRole.CLIENT);
		when(userService.authenticate("anna@mail.com", "secret-password")).thenReturn(user);
		when(tokenService.issue(ID, UserRole.CLIENT)).thenReturn("token");

		AuthenticatedUser authenticated = processor.login("anna@mail.com", "secret-password");

		assertThat(authenticated.user()).isSameAs(user);
		assertThat(authenticated.token()).isEqualTo("token");
	}

	@Test
	void issuesNoTokenForWrongCredentials() {
		when(userService.authenticate("anna@mail.com", "wrong"))
			.thenThrow(new CustomException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		assertFailsWithStatus(() -> processor.login("anna@mail.com", "wrong"), HttpStatus.UNAUTHORIZED);
		verifyNoInteractions(tokenService);
	}

	private static UserEntity user(UserRole role) {
		UserEntity user = new UserEntity();
		user.setId(ID);
		user.setRole(role);
		return user;
	}

}
