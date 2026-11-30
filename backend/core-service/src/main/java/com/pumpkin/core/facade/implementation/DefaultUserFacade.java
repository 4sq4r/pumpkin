package com.pumpkin.core.facade.implementation;

import com.pumpkin.core.facade.UserFacade;
import com.pumpkin.core.mapper.UserMapper;
import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.LoginDTO;
import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.processor.UserProcessor;
import com.pumpkin.core.service.UserService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultUserFacade implements UserFacade {

	private final UserMapper mapper;
	private final UserService service;
	private final UserProcessor processor;

	@Override
	public AuthenticationDTO register(UserDTO dto) {
		return mapper.toDTO(
				processor.register(dto.getName(), dto.getEmail(), dto.getPhone(), dto.getPassword(), dto.getRole()));
	}

	@Override
	public AuthenticationDTO login(LoginDTO dto) {
		return mapper.toDTO(processor.login(dto.getEmail(), dto.getPassword()));
	}

	@Override
	public UserDTO findOne(UUID id) {
		return mapper.toDTO(service.findById(id));
	}

}
