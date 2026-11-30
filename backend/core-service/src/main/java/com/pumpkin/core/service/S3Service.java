package com.pumpkin.core.service;

import com.pumpkin.core.configuration.s3.S3Properties;
import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.model.enums.ImageFormat;
import com.pumpkin.core.util.ErrorMessageSource;
import java.io.IOException;
import java.util.UUID;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3Service {

	private final S3Properties properties;
	private final S3Client client;

	public <T> T uploadPhoto(MultipartFile file, String folder, Function<String, T> attachToOwner) {
		String key = uploadPhoto(file, folder);
		try {
			return attachToOwner.apply(key);
		}
		catch (RuntimeException e) {
			deleteQuietly(key);
			throw e;
		}
	}

	public void deleteQuietly(String key) {
		try {
			client.deleteObject(DeleteObjectRequest.builder().bucket(properties.getBucket()).key(key).build());
		}
		catch (SdkException e) {
			log.warn("Unable to delete file: {}", key, e);
		}
	}

	public String getPublicUrl(String key) {
		return properties.getPublicUrl() + "/" + key;
	}

	private String uploadPhoto(MultipartFile file, String folder) {
		byte[] content = readContent(file);
		ImageFormat format = ImageFormat.detect(content);
		String key = folder + "/" + UUID.randomUUID() + "." + format.getExtension();
		try {
			PutObjectRequest request = PutObjectRequest.builder()
				.bucket(properties.getBucket())
				.key(key)
				.contentType(format.getContentType())
				.build();
			client.putObject(request, RequestBody.fromBytes(content));
			return key;
		}
		catch (SdkException e) {
			log.error("Unable to upload file: {}", key, e);
			throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorMessageSource.PHOTO_UPLOAD_FAILED.getText(key), e);
		}
	}

	private static byte[] readContent(MultipartFile file) {
		try {
			return file.getBytes();
		}
		catch (IOException e) {
			throw new CustomException(HttpStatus.BAD_REQUEST, ErrorMessageSource.PHOTO_IS_EMPTY.getText(), e);
		}
	}

}
