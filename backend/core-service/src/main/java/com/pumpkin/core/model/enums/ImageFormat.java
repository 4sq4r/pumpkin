package com.pumpkin.core.model.enums;

import com.pumpkin.core.exception.CustomException;
import com.pumpkin.core.util.ErrorMessageSource;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ImageFormat {

	JPEG("image/jpeg", "jpg"),
	PNG("image/png", "png"),
	WEBP("image/webp", "webp");

	public static final int MAX_SIZE_MEGABYTES = 10;
	public static final int MAX_SIZE_BYTES = MAX_SIZE_MEGABYTES * 1024 * 1024;

	private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
	private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
	private static final byte[] RIFF_SIGNATURE = "RIFF".getBytes(StandardCharsets.US_ASCII);
	private static final byte[] WEBP_SIGNATURE = "WEBP".getBytes(StandardCharsets.US_ASCII);
	private static final int WEBP_SIGNATURE_OFFSET = 8;

	private final String contentType;
	private final String extension;

	public static ImageFormat detect(byte[] content) {
		if (content == null || content.length == 0) {
			throw badRequest(ErrorMessageSource.PHOTO_IS_EMPTY.getText());
		}
		if (content.length > MAX_SIZE_BYTES) {
			throw badRequest(ErrorMessageSource.PHOTO_IS_TOO_LARGE.getText(MAX_SIZE_MEGABYTES));
		}
		if (hasSignature(content, 0, JPEG_SIGNATURE)) {
			return JPEG;
		}
		if (hasSignature(content, 0, PNG_SIGNATURE)) {
			return PNG;
		}
		if (hasSignature(content, 0, RIFF_SIGNATURE) && hasSignature(content, WEBP_SIGNATURE_OFFSET, WEBP_SIGNATURE)) {
			return WEBP;
		}
		throw badRequest(ErrorMessageSource.PHOTO_FORMAT_NOT_SUPPORTED.getText());
	}

	private static boolean hasSignature(byte[] content, int offset, byte[] signature) {
		int end = offset + signature.length;
		return content.length >= end && Arrays.equals(content, offset, end, signature, 0, signature.length);
	}

	private static CustomException badRequest(String message) {
		return new CustomException(HttpStatus.BAD_REQUEST, message);
	}

}
