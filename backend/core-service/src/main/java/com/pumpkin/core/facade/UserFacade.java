package com.pumpkin.core.facade;

import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.LoginDTO;
import com.pumpkin.core.model.dto.UserDTO;
import java.util.UUID;

public interface UserFacade {

	AuthenticationDTO register(UserDTO dto);

	AuthenticationDTO login(LoginDTO dto);

	UserDTO findOne(UUID id);

}
