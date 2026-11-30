package com.pumpkin.core.util;

public enum ErrorMessageSource {

	CATEGORY_NOT_FOUND("Category not found: %s"),
	CATEGORY_ALREADY_EXISTS("Category already exists: %s"),
	CATEGORY_HAS_OFFERINGS("Category still has services: %s"),
	OFFERING_NOT_FOUND("Service not found: %s"),
	OFFERINGS_NOT_FOUND("Services not found: %s"),
	PHOTO_NOT_FOUND("Photo not found: %s"),
	USER_ALREADY_EXISTS("User with email already exists: %s"),
	USER_NOT_FOUND("User not found: %s"),
	INVALID_CREDENTIALS("Invalid email or password"),
	PHOTO_LIMIT_REACHED("A service can have at most %s photos"),
	PHOTO_IS_EMPTY("Photo must not be empty"),
	PHOTO_IS_TOO_LARGE("Photo must be at most %s MB"),
	PHOTO_FORMAT_NOT_SUPPORTED("Photo must be a JPEG, PNG or WebP image"),
	PHOTO_UPLOAD_FAILED("Unable to upload photo: %s");

	private final String text;

	ErrorMessageSource(String text) {
		this.text = text;
	}

	public String getText(Object... params) {
		return String.format(text, params);
	}

}
