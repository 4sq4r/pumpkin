package com.pumpkin.core.facade.implementation;

import com.pumpkin.core.facade.UserFacade;
import com.pumpkin.core.mapper.UserMapper;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultUserFacade implements UserFacade {

	private final UserMapper mapper;
	private final UserService service;

	@Override
	public UserDTO register(UserDTO dto) {
		return mapper.toDTO(
				service.register(dto.getName(), dto.getEmail(), dto.getPhone(), dto.getPassword(), dto.getRole()));
	}

}
