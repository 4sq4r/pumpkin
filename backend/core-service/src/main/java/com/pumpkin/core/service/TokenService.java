package com.pumpkin.core.service;

import com.pumpkin.core.configuration.security.JwtConfiguration;
import com.pumpkin.core.configuration.security.JwtProperties;
import com.pumpkin.core.model.enums.UserRole;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenService {

	public static final String ROLE_CLAIM = "role";

	private final JwtEncoder encoder;
	private final JwtProperties properties;

	public String issue(UUID userId, UserRole role) {
		Instant issuedAt = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.subject(userId.toString())
			.claim(ROLE_CLAIM, role.name())
			.issuedAt(issuedAt)
			.expiresAt(issuedAt.plus(properties.getTtl()))
			.build();
		JwsHeader header = JwsHeader.with(JwtConfiguration.ALGORITHM).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
