package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.pumpkin.core.WebSecurityTestConfiguration;
import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.facade.UserFacade;
import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.LoginDTO;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.enums.UserRole;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(UserController.class)
@Import(WebSecurityTestConfiguration.class)
class UserControllerTest {

	private static final UUID ID = UUID.randomUUID();
	private static final String REGISTRATION_JSON = """
			{"name": "Anna", "email": "anna@mail.com", "phone": "+7 700 000 00 00",
			 "password": "secret-password", "role": "PROVIDER"}
			""";
	private static final String LOGIN_JSON = """
			{"email": "anna@mail.com", "password": "secret-password"}
			""";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private UserFacade facade;

	@Test
	void registersUserAndReturnsTokenWithoutPassword() {
		when(facade.register(any())).thenReturn(authentication());

		MvcTestResult result = post("/api/users/registration", REGISTRATION_JSON).exchange();

		assertThat(result).hasStatus(HttpStatus.CREATED).bodyJson().doesNotHavePath("$.user.password");
		assertThat(result).bodyJson().extractingPath("$.token").isEqualTo("token");
		assertThat(result).bodyJson().extractingPath("$.user.role").isEqualTo("PROVIDER");

		ArgumentCaptor<UserDTO> request = ArgumentCaptor.forClass(UserDTO.class);
		verify(facade).register(request.capture());
		assertThat(request.getValue().getPassword()).isEqualTo("secret-password");
		assertThat(request.getValue().getRole()).isEqualTo(UserRole.PROVIDER);
	}

	@Test
	void rejectsInvalidRegistration() {
		String invalid = """
				{"name": "", "email": "not-an-email", "phone": "abc", "password": "short"}
				""";

		assertThat(post("/api/users/registration", invalid)).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields")
			.asMap()
			.containsOnlyKeys("name", "email", "phone", "password", "role");
		verifyNoInteractions(facade);
	}

	@Test
	void returnsConflictFromFacade() {
		when(facade.register(any())).thenThrow(new CustomException(HttpStatus.CONFLICT, "exists"));

		assertThat(post("/api/users/registration", REGISTRATION_JSON)).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void logsUserIn() {
		when(facade.login(any())).thenReturn(authentication());

		assertThat(post("/api/users/login", LOGIN_JSON)).hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.token")
			.isEqualTo("token");

		ArgumentCaptor<LoginDTO> request = ArgumentCaptor.forClass(LoginDTO.class);
		verify(facade).login(request.capture());
		assertThat(request.getValue().getEmail()).isEqualTo("anna@mail.com");
		assertThat(request.getValue().getPassword()).isEqualTo("secret-password");
	}

	@Test
	void rejectsInvalidLogin() {
		assertThat(post("/api/users/login", "{}")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields")
			.asMap()
			.containsOnlyKeys("email", "password");
		verifyNoInteractions(facade);
	}

	@Test
	void returnsUnauthorizedForWrongCredentials() {
		when(facade.login(any())).thenThrow(new CustomException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		assertThat(post("/api/users/login", LOGIN_JSON)).hasStatus(HttpStatus.UNAUTHORIZED)
			.bodyJson()
			.extractingPath("$.message")
			.isEqualTo("Invalid email or password");
	}

	@Test
	void returnsCurrentUserFromToken() {
		when(facade.findOne(ID)).thenReturn(user());

		assertThat(mvc.get().uri("/api/users/me").with(jwt().jwt(token -> token.subject(ID.toString()))))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.id")
			.isEqualTo(ID.toString());
	}

	@Test
	void rejectsCurrentUserRequestWithoutToken() {
		assertThat(mvc.get().uri("/api/users/me")).hasStatus(HttpStatus.UNAUTHORIZED);
		verifyNoInteractions(facade);
	}

	private MockMvcTester.MockMvcRequestBuilder post(String uri, String body) {
		return mvc.post().uri(uri).contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private static AuthenticationDTO authentication() {
		AuthenticationDTO authentication = new AuthenticationDTO();
		authentication.setToken("token");
		authentication.setUser(user());
		return authentication;
	}

	private static UserDTO user() {
		UserDTO user = new UserDTO();
		user.setId(ID);
		user.setName("Anna");
		user.setPassword("must-not-leak");
		user.setRole(UserRole.PROVIDER);
		return user;
	}

}
