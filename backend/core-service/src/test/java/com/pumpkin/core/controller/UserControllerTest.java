package com.pumpkin.core.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.facade.UserFacade;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.enums.UserRole;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(UserController.class)
class UserControllerTest {

	private static final String REGISTRATION_JSON = """
			{"name": "Anna", "email": "anna@mail.com", "phone": "+7 700 000 00 00",
			 "password": "secret-password", "role": "PROVIDER"}
			""";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private UserFacade facade;

	@Test
	void registersUserWithoutReturningPassword() {
		UserDTO registered = new UserDTO();
		registered.setId(UUID.randomUUID());
		registered.setName("Anna");
		registered.setPassword("must-not-leak");
		registered.setRole(UserRole.PROVIDER);
		when(facade.register(any())).thenReturn(registered);

		MvcTestResult result = post(REGISTRATION_JSON).exchange();

		assertThat(result).hasStatus(HttpStatus.CREATED).bodyJson().doesNotHavePath("$.password");
		assertThat(result).bodyJson().extractingPath("$.role").isEqualTo("PROVIDER");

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

		assertThat(post(invalid)).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.invalidFields")
			.asMap()
			.containsOnlyKeys("name", "email", "phone", "password", "role");
		verifyNoInteractions(facade);
	}

	@Test
	void returnsConflictFromFacade() {
		when(facade.register(any())).thenThrow(new CustomException(HttpStatus.CONFLICT, "exists"));

		assertThat(post(REGISTRATION_JSON)).hasStatus(HttpStatus.CONFLICT);
	}

	private MockMvcTester.MockMvcRequestBuilder post(String body) {
		return mvc.post().uri("/api/users/registration").contentType(MediaType.APPLICATION_JSON).content(body);
	}

}
