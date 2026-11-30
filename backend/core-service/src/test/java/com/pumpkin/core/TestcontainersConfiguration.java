package com.pumpkin.core;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	public static final String MEDIA_BUCKET = "pumpkin-media-test";

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:18"));
	}

	@Bean
	MinIOContainer minioContainer() {
		return new MinIOContainer(
				DockerImageName.parse("cgr.dev/chainguard/minio:latest").asCompatibleSubstituteFor("minio/minio"));
	}

	@Bean
	DynamicPropertyRegistrar minioProperties(MinIOContainer minio) {
		return registry -> {
			registry.add("s3.endpoint", minio::getS3URL);
			registry.add("s3.access-key", minio::getUserName);
			registry.add("s3.secret-key", minio::getPassword);
			registry.add("s3.bucket", () -> MEDIA_BUCKET);
			registry.add("s3.public-url", () -> minio.getS3URL() + "/" + MEDIA_BUCKET);
			registry.add("s3.auto-create-bucket", () -> "true");
		};
	}

}
