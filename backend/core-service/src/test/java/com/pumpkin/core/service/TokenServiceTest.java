package com.pumpkin.core.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.configuration.security.JwtConfiguration;
import com.pumpkin.core.configuration.security.JwtProperties;
import com.pumpkin.core.model.enums.UserRole;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class TokenServiceTest {

	private static final JwtProperties PROPERTIES = new JwtProperties("test-secret-key-that-is-long-enough-for-hs256",
			Duration.ofHours(2));

	private final JwtConfiguration configuration = new JwtConfiguration();

	private final JwtDecoder decoder = configuration.jwtDecoder(PROPERTIES);

	private final TokenService service = new TokenService(configuration.jwtEncoder(PROPERTIES), PROPERTIES);

	@Test
	void issuesSignedTokenWithUserIdAndRole() {
		UUID userId = UUID.randomUUID();

		Jwt token = decoder.decode(service.issue(userId, UserRole.PROVIDER));

		assertThat(token.getSubject()).isEqualTo(userId.toString());
		assertThat(token.getClaimAsString(TokenService.ROLE_CLAIM)).isEqualTo("PROVIDER");
	}

	@Test
	void issuesTokenThatExpiresAfterConfiguredTtl() {
		Jwt token = decoder.decode(service.issue(UUID.randomUUID(), UserRole.CLIENT));

		assertThat(Duration.between(token.getIssuedAt(), token.getExpiresAt())).isEqualTo(PROPERTIES.getTtl());
		assertThat(token.getExpiresAt()).isAfter(Instant.now());
	}

}
