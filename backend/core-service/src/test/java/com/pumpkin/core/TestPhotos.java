package com.pumpkin.core;

import java.nio.charset.StandardCharsets;

public final class TestPhotos {

	public static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 13};
	public static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16};
	public static final byte[] WEBP = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);
	public static final byte[] NOT_AN_IMAGE = "<html></html>".getBytes(StandardCharsets.US_ASCII);

	private TestPhotos() {
	}

}
