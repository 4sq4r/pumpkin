package com.pumpkin.core.model.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pumpkin.core.TestPhotos;
import com.pumpkin.core.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ImageFormatTest {

	@Test
	void detectsSupportedFormatsBySignature() {
		assertThat(ImageFormat.detect(TestPhotos.PNG)).isEqualTo(ImageFormat.PNG);
		assertThat(ImageFormat.detect(TestPhotos.JPEG)).isEqualTo(ImageFormat.JPEG);
		assertThat(ImageFormat.detect(TestPhotos.WEBP)).isEqualTo(ImageFormat.WEBP);
	}

	@Test
	void rejectsContentThatIsNotAnImage() {
		assertThatThrownBy(() -> ImageFormat.detect(TestPhotos.NOT_AN_IMAGE))
			.isInstanceOf(CustomException.class)
			.hasMessage("Photo must be a JPEG, PNG or WebP image")
			.extracting("httpStatus")
			.isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	void rejectsEmptyContent() {
		assertThatThrownBy(() -> ImageFormat.detect(new byte[0])).hasMessage("Photo must not be empty");
	}

	@Test
	void rejectsTooLargeContent() {
		byte[] tooLarge = new byte[ImageFormat.MAX_SIZE_BYTES + 1];
		System.arraycopy(TestPhotos.PNG, 0, tooLarge, 0, TestPhotos.PNG.length);

		assertThatThrownBy(() -> ImageFormat.detect(tooLarge)).hasMessage("Photo must be at most 10 MB");
	}

}
