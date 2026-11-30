package com.pumpkin.core.facade.implementation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.pumpkin.core.mapper.UserMapper;
import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.LoginDTO;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.model.value.AuthenticatedUser;
import com.pumpkin.core.processor.UserProcessor;
import com.pumpkin.core.service.UserService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultUserFacadeTest {

	@Mock
	private UserMapper mapper;

	@Mock
	private UserService service;

	@Mock
	private UserProcessor processor;

	@InjectMocks
	private DefaultUserFacade facade;

	@Test
	void registersUserFromRequest() {
		UserDTO request = new UserDTO();
		request.setName("Anna");
		request.setEmail("anna@mail.com");
		request.setPhone("+77000000000");
		request.setPassword("secret-password");
		request.setRole(UserRole.CLIENT);
		AuthenticatedUser authenticated = new AuthenticatedUser(new UserEntity(), "token");
		AuthenticationDTO response = new AuthenticationDTO();
		when(processor.register("Anna", "anna@mail.com", "+77000000000", "secret-password", UserRole.CLIENT))
			.thenReturn(authenticated);
		when(mapper.toDTO(authenticated)).thenReturn(response);

		assertThat(facade.register(request)).isSameAs(response);
	}

	@Test
	void logsUserInWithCredentials() {
		LoginDTO request = new LoginDTO();
		request.setEmail("anna@mail.com");
		request.setPassword("secret-password");
		AuthenticatedUser authenticated = new AuthenticatedUser(new UserEntity(), "token");
		AuthenticationDTO response = new AuthenticationDTO();
		when(processor.login("anna@mail.com", "secret-password")).thenReturn(authenticated);
		when(mapper.toDTO(authenticated)).thenReturn(response);

		assertThat(facade.login(request)).isSameAs(response);
	}

	@Test
	void findsUserById() {
		UUID id = UUID.randomUUID();
		UserEntity entity = new UserEntity();
		UserDTO response = new UserDTO();
		when(service.findById(id)).thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(response);

		assertThat(facade.findOne(id)).isSameAs(response);
	}

}
