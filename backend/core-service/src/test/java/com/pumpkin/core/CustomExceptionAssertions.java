package com.pumpkin.core;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pumpkin.core.exception.CustomException;
import org.springframework.http.HttpStatus;

public final class CustomExceptionAssertions {

	private CustomExceptionAssertions() {
	}

	public static void assertFailsWithStatus(Runnable action, HttpStatus status) {
		assertThatThrownBy(action::run).isInstanceOf(CustomException.class)
			.extracting("httpStatus")
			.isEqualTo(status);
	}

}
