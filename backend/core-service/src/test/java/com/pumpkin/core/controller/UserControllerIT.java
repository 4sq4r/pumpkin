package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.AbstractIntegrationTest;
import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.enums.UserRole;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.client.RestTestClient;

class UserControllerIT extends AbstractIntegrationTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void registersProviderWithHashedPassword() {
		AuthenticationDTO registered = registerUser("Anna@Mail.com", "PROVIDER");
		UserDTO user = registered.getUser();

		assertThat(user.getId()).isNotNull();
		assertThat(user.getEmail()).isEqualTo("anna@mail.com");
		assertThat(user.getRole()).isEqualTo(UserRole.PROVIDER);
		assertThat(user.getPassword()).isNull();

		String storedHash = jdbcTemplate.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class,
				user.getId());
		assertThat(storedHash).isNotEqualTo("secret-password");
		assertThat(passwordEncoder.matches("secret-password", storedHash)).isTrue();
	}

	@Test
	void registersClient() {
		registration("client@mail.com", "CLIENT").expectStatus()
			.isCreated()
			.expectBody()
			.jsonPath("$.user.role")
			.isEqualTo("CLIENT");
	}

	@Test
	void responseNeverContainsPassword() {
		registration("anna@mail.com", "CLIENT").expectStatus()
			.isCreated()
			.expectBody()
			.jsonPath("$.user.password")
			.doesNotExist();
	}

	@Test
	void registrationTokenOpensCurrentUser() {
		AuthenticationDTO registered = registerUser("anna@mail.com", "CLIENT");

		UserDTO current = currentUser(registered.getToken()).expectStatus()
			.isOk()
			.expectBody(UserDTO.class)
			.returnResult()
			.getResponseBody();

		assertThat(current.getId()).isEqualTo(registered.getUser().getId());
		assertThat(current.getEmail()).isEqualTo("anna@mail.com");
	}

	@Test
	void rejectsEmailThatIsAlreadyRegisteredIgnoringCase() {
		registerUser("anna@mail.com", "CLIENT");

		registration("ANNA@mail.com", "PROVIDER").expectStatus()
			.isEqualTo(409)
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("User with email already exists: anna@mail.com");
	}

	@Test
	void rejectsInvalidRegistration() {
		anonymousClient.post()
			.uri("/api/users/registration")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Anna", "email", "anna@mail.com", "password", "short", "role", "CLIENT"))
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody()
			.jsonPath("$.invalidFields.password")
			.isEqualTo("Password must be from 8 to 72 characters.");
	}

	@Test
	void logsInWithEmailInAnyCaseAndReturnsWorkingToken() {
		AuthenticationDTO registered = registerUser("anna@mail.com", "PROVIDER");

		AuthenticationDTO loggedIn = login(" ANNA@mail.com ", "secret-password").expectStatus()
			.isOk()
			.expectBody(AuthenticationDTO.class)
			.returnResult()
			.getResponseBody();

		assertThat(loggedIn.getUser().getId()).isEqualTo(registered.getUser().getId());
		assertThat(loggedIn.getUser().getPassword()).isNull();
		currentUser(loggedIn.getToken()).expectStatus().isOk();
	}

	@Test
	void rejectsWrongPassword() {
		registerUser("anna@mail.com", "PROVIDER");

		login("anna@mail.com", "wrong-password").expectStatus()
			.isUnauthorized()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Invalid email or password");
	}

	@Test
	void rejectsUnknownEmailWithSameMessage() {
		login("ghost@mail.com", "secret-password").expectStatus()
			.isUnauthorized()
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("Invalid email or password");
	}

	@Test
	void rejectsInvalidLogin() {
		anonymousClient.post()
			.uri("/api/users/login")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("email", ""))
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody()
			.jsonPath("$.invalidFields.password")
			.isEqualTo("Password must not be empty.");
	}

	@Test
	void rejectsCurrentUserWithoutToken() {
		anonymousClient.get().uri("/api/users/me").exchange().expectStatus().isUnauthorized();
	}

	@Test
	void rejectsCurrentUserWithForgedToken() {
		currentUser("not-a-real-token").expectStatus().isUnauthorized();
	}

	private RestTestClient.ResponseSpec login(String email, String password) {
		return anonymousClient.post()
			.uri("/api/users/login")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("email", email, "password", password))
			.exchange();
	}

	private RestTestClient.ResponseSpec currentUser(String token) {
		return anonymousClient.get()
			.uri("/api/users/me")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.exchange();
	}

}
