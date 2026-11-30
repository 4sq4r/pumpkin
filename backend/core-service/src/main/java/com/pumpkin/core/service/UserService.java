package com.pumpkin.core.service;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.repository.UserRepository;
import com.pumpkin.core.util.ErrorMessageSource;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository repository;
	private final PasswordEncoder passwordEncoder;

	@Transactional(rollbackFor = Exception.class)
	public UserEntity register(String name, String email, String phone, String password, UserRole role) {
		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
			throw new CustomException(HttpStatus.CONFLICT,
					ErrorMessageSource.USER_ALREADY_EXISTS.getText(normalizedEmail));
		}
		UserEntity entity = new UserEntity();
		entity.setName(name.trim());
		entity.setEmail(normalizedEmail);
		entity.setPhone(StringUtils.hasText(phone) ? phone.trim() : null);
		entity.setPasswordHash(passwordEncoder.encode(password));
		entity.setRole(role);
		return repository.save(entity);
	}

}
