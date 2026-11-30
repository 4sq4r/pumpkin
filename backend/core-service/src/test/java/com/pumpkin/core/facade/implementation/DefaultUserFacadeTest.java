package com.pumpkin.core.facade.implementation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.pumpkin.core.mapper.UserMapper;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.service.UserService;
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
		UserEntity entity = new UserEntity();
		UserDTO response = new UserDTO();
		when(service.register("Anna", "anna@mail.com", "+77000000000", "secret-password", UserRole.CLIENT))
			.thenReturn(entity);
		when(mapper.toDTO(entity)).thenReturn(response);

		assertThat(facade.register(request)).isSameAs(response);
	}

}
