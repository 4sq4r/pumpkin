package com.pumpkin.core.configuration.security;

import java.time.Duration;
import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Value
@ConfigurationProperties("jwt")
public class JwtProperties {

	String secret;

	Duration ttl;

}
