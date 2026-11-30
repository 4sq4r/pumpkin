package com.pumpkin.core.configuration.s3;

import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

@Slf4j
@Configuration
@EnableConfigurationProperties(S3Properties.class)
public class S3Configuration {

	private static final String PUBLIC_READ_POLICY = """
			{
			  "Version": "2012-10-17",
			  "Statement": [{
			    "Effect": "Allow",
			    "Principal": {"AWS": ["*"]},
			    "Action": ["s3:GetObject"],
			    "Resource": ["arn:aws:s3:::%s/*"]
			  }]
			}
			""";

	@Bean(destroyMethod = "close")
	public S3Client s3Client(S3Properties properties) {
		S3Client client = buildClient(properties);
		if (properties.isAutoCreateBucket()) {
			createPublicReadBucketIfMissing(client, properties.getBucket());
		}
		return client;
	}

	private static S3Client buildClient(S3Properties properties) {
		S3ClientBuilder builder = S3Client.builder()
			.region(Region.of(properties.getRegion()))
			.credentialsProvider(credentials(properties))
			.forcePathStyle(properties.isPathStyleAccess());
		if (properties.hasCustomEndpoint()) {
			builder.endpointOverride(URI.create(properties.getEndpoint()));
		}
		return builder.build();
	}

	private static AwsCredentialsProvider credentials(S3Properties properties) {
		if (properties.hasStaticCredentials()) {
			return StaticCredentialsProvider
				.create(AwsBasicCredentials.create(properties.getAccessKey(), properties.getSecretKey()));
		}
		return DefaultCredentialsProvider.builder().build();
	}

	private static void createPublicReadBucketIfMissing(S3Client client, String bucket) {
		if (bucketExists(client, bucket)) {
			return;
		}
		client.createBucket(request -> request.bucket(bucket));
		client.putBucketPolicy(request -> request.bucket(bucket).policy(PUBLIC_READ_POLICY.formatted(bucket)));
		log.info("Created public-read bucket {}", bucket);
	}

	private static boolean bucketExists(S3Client client, String bucket) {
		try {
			client.headBucket(request -> request.bucket(bucket));
			return true;
		}
		catch (NoSuchBucketException e) {
			return false;
		}
	}

}
