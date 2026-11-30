package com.pumpkin.core.configuration.s3;

import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Value
@ConfigurationProperties("s3")
public class S3Properties {

	String endpoint;

	String region;

	String accessKey;

	String secretKey;

	String bucket;

	String publicUrl;

	boolean pathStyleAccess;

	boolean autoCreateBucket;

	public boolean hasCustomEndpoint() {
		return endpoint != null && !endpoint.isBlank();
	}

	public boolean hasStaticCredentials() {
		return accessKey != null && !accessKey.isBlank();
	}

}
