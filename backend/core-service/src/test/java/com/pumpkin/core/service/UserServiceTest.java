package com.pumpkin.core.service;

import static com.pumpkin.core.CustomExceptionAssertions.assertFailsWithStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pumpkin.core.model.entity.UserEntity;
import com.pumpkin.core.model.enums.UserRole;
import com.pumpkin.core.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository repository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserService service;

	@Test
	void registersUserWithNormalizedEmailAndHashedPassword() {
		when(passwordEncoder.encode("secret-password")).thenReturn("hashed");
		when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserEntity user = service.register(" Anna ", " Anna@Mail.COM ", " +7 700 000 00 00 ", "secret-password",
				UserRole.PROVIDER);

		assertThat(user.getName()).isEqualTo("Anna");
		assertThat(user.getEmail()).isEqualTo("anna@mail.com");
		assertThat(user.getPhone()).isEqualTo("+7 700 000 00 00");
		assertThat(user.getPasswordHash()).isEqualTo("hashed");
		assertThat(user.getRole()).isEqualTo(UserRole.PROVIDER);
	}

	@Test
	void storesBlankPhoneAsMissing() {
		when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		assertThat(service.register("Anna", "anna@mail.com", " ", "secret-password", UserRole.CLIENT).getPhone())
			.isNull();
	}

	@Test
	void rejectsAlreadyRegisteredEmail() {
		when(repository.existsByEmailIgnoreCase("anna@mail.com")).thenReturn(true);

		assertFailsWithStatus(() -> service.register("Anna", "ANNA@mail.com", null, "secret-password", UserRole.CLIENT),
				HttpStatus.CONFLICT);
		verify(repository, never()).save(any());
	}

	@Test
	void authenticatesUserWithMatchingPassword() {
		UserEntity user = storedUser();
		when(repository.findByEmailIgnoreCase("anna@mail.com")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("secret-password", "hashed")).thenReturn(true);

		assertThat(service.authenticate(" Anna@Mail.com ", "secret-password")).isSameAs(user);
	}

	@Test
	void rejectsWrongPassword() {
		when(repository.findByEmailIgnoreCase("anna@mail.com")).thenReturn(Optional.of(storedUser()));
		when(passwordEncoder.matches("wrong-password", "hashed")).thenReturn(false);

		assertFailsWithStatus(() -> service.authenticate("anna@mail.com", "wrong-password"), HttpStatus.UNAUTHORIZED);
	}

	@Test
	void rejectsUnknownEmail() {
		when(repository.findByEmailIgnoreCase("ghost@mail.com")).thenReturn(Optional.empty());

		assertFailsWithStatus(() -> service.authenticate("ghost@mail.com", "secret-password"), HttpStatus.UNAUTHORIZED);
		verify(passwordEncoder, never()).matches(any(), any());
	}

	@Test
	void findsUserById() {
		UUID id = UUID.randomUUID();
		UserEntity user = storedUser();
		when(repository.findById(id)).thenReturn(Optional.of(user));

		assertThat(service.findById(id)).isSameAs(user);
	}

	@Test
	void failsWhenUserIsMissing() {
		UUID id = UUID.randomUUID();
		when(repository.findById(id)).thenReturn(Optional.empty());

		assertFailsWithStatus(() -> service.findById(id), HttpStatus.NOT_FOUND);
	}

	private static UserEntity storedUser() {
		UserEntity user = new UserEntity();
		user.setEmail("anna@mail.com");
		user.setPasswordHash("hashed");
		return user;
	}

}
