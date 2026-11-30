package com.pumpkin.core.mapper;

import com.pumpkin.core.model.dto.UserDTO;
import com.pumpkin.core.model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

	@Mapping(target = "password", ignore = true)
	UserDTO toDTO(UserEntity entity);

}
