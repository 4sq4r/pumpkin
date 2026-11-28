package com.pumpkin.core.presentation.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test endpoint that checks the frontend can reach the backend.
 */
@RestController
@RequestMapping("/api/hello")
public class HelloController {

	static final String MESSAGE = "Hello, World!";

	@GetMapping
	public HelloResponse hello() {
		return new HelloResponse(MESSAGE);
	}

}
