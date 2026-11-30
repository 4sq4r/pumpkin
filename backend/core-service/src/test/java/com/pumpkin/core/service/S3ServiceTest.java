package com.pumpkin.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.configuration.s3.S3Properties;
import com.pumpkin.core.exception.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@ExtendWith(MockitoExtension.class)
class S3ServiceTest {

	private static final String BUCKET = "media";
	private static final String PUBLIC_URL = "http://localhost:9000/media";

	@Mock
	private S3Client client;

	private S3Service service;

	@BeforeEach
	void setUp() {
		S3Properties properties = new S3Properties(null, "us-east-1", null, null, BUCKET, PUBLIC_URL, true, false);
		service = new S3Service(properties, client);
	}

	@Test
	void uploadsPhotoIntoFolderAndPassesKeyToOwner() {
		String result = service.uploadPhoto(png(), "categories/1", key -> "attached:" + key);

		ArgumentCaptor<PutObjectRequest> request = ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(client).putObject(request.capture(), any(RequestBody.class));
		assertThat(request.getValue().bucket()).isEqualTo(BUCKET);
		assertThat(request.getValue().contentType()).isEqualTo("image/png");
		assertThat(request.getValue().key()).startsWith("categories/1/").endsWith(".png");
		assertThat(result).isEqualTo("attached:" + request.getValue().key());
	}

	@Test
	void rejectsNonImageWithoutUploading() {
		MockMultipartFile file = new MockMultipartFile("file", "page.html", "image/png", TestPhotos.NOT_AN_IMAGE);

		assertThatThrownBy(() -> service.uploadPhoto(file, "categories/1", key -> key))
			.isInstanceOf(CustomException.class);
		verifyNoInteractions(client);
	}

	@Test
	void deletesUploadedPhotoWhenAttachingFails() {
		IllegalStateException failure = new IllegalStateException("database is down");

		assertThatThrownBy(() -> service.uploadPhoto(png(), "categories/1", key -> {
			throw failure;
		})).isSameAs(failure);

		ArgumentCaptor<PutObjectRequest> uploaded = ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(client).putObject(uploaded.capture(), any(RequestBody.class));
		verify(client).deleteObject(DeleteObjectRequest.builder().bucket(BUCKET).key(uploaded.getValue().key()).build());
	}

	@Test
	void reportsUploadFailureAsServerError() {
		doThrow(SdkClientException.create("unreachable")).when(client)
			.putObject(any(PutObjectRequest.class), any(RequestBody.class));

		assertThatThrownBy(() -> service.uploadPhoto(png(), "categories/1", key -> key))
			.isInstanceOf(CustomException.class)
			.hasMessageStartingWith("Unable to upload photo");
	}

	@Test
	void ignoresDeleteFailures() {
		doThrow(SdkClientException.create("unreachable")).when(client).deleteObject(any(DeleteObjectRequest.class));

		assertThatNoException().isThrownBy(() -> service.deleteQuietly("categories/1/photo.png"));
	}

	@Test
	void buildsPublicUrlFromKey() {
		assertThat(service.getPublicUrl("categories/1/photo.png"))
			.isEqualTo("http://localhost:9000/media/categories/1/photo.png");
	}

	private static MockMultipartFile png() {
		return new MockMultipartFile("file", "photo.png", "image/png", TestPhotos.PNG);
	}

}
