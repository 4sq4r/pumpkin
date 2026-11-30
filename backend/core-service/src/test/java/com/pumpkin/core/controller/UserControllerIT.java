package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.AbstractIntegrationTest;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.enums.UserRole;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
		UserDTO registered = register("Anna@Mail.com", "PROVIDER").expectStatus()
			.isCreated()
			.expectBody(UserDTO.class)
			.returnResult()
			.getResponseBody();

		assertThat(registered.getId()).isNotNull();
		assertThat(registered.getEmail()).isEqualTo("anna@mail.com");
		assertThat(registered.getRole()).isEqualTo(UserRole.PROVIDER);
		assertThat(registered.getPassword()).isNull();

		String storedHash = jdbcTemplate.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class,
				registered.getId());
		assertThat(storedHash).isNotEqualTo("secret-password");
		assertThat(passwordEncoder.matches("secret-password", storedHash)).isTrue();
	}

	@Test
	void registersClient() {
		register("client@mail.com", "CLIENT").expectStatus().isCreated().expectBody().jsonPath("$.role").isEqualTo("CLIENT");
	}

	@Test
	void responseNeverContainsPassword() {
		register("anna@mail.com", "CLIENT").expectStatus().isCreated().expectBody().jsonPath("$.password").doesNotExist();
	}

	@Test
	void rejectsEmailThatIsAlreadyRegisteredIgnoringCase() {
		register("anna@mail.com", "CLIENT").expectStatus().isCreated();

		register("ANNA@mail.com", "PROVIDER").expectStatus()
			.isEqualTo(409)
			.expectBody()
			.jsonPath("$.message")
			.isEqualTo("User with email already exists: anna@mail.com");
	}

	@Test
	void rejectsInvalidRegistration() {
		client.post()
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

	private RestTestClient.ResponseSpec register(String email, String role) {
		return client.post()
			.uri("/api/users/registration")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Anna", "email", email, "phone", "+7 700 000 00 00", "password", "secret-password",
					"role", role))
			.exchange();
	}

}
