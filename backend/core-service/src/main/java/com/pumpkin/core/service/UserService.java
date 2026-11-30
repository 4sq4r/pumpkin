package com.pumpkin.core.service;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.repository.UserRepository;
import com.pumpkin.core.util.ErrorMessageSource;
import java.util.Locale;
import java.util.UUID;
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
		String normalizedEmail = normalize(email);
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

	@Transactional(readOnly = true)
	public UserEntity authenticate(String email, String password) {
		return repository.findByEmailIgnoreCase(normalize(email))
			.filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
			.orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED,
					ErrorMessageSource.INVALID_CREDENTIALS.getText()));
	}

	@Transactional(readOnly = true)
	public UserEntity findById(UUID id) {
		return repository.findById(id)
			.orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, ErrorMessageSource.USER_NOT_FOUND.getText(id)));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

}
