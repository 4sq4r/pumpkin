package com.pumpkin.core.model.value;

import com.pumpkin.core.model.entity.UserEntity;

public record AuthenticatedUser(UserEntity user, String token) {
}
