package com.pumpkin.core.presentation.hello;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.WebSecurityTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Unit test: only the web layer with this controller, no database.
 */
@WebMvcTest(HelloController.class)
@Import(WebSecurityTestConfiguration.class)
class HelloControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void returnsHelloMessage() {
		assertThat(mvc.get().uri("/api/hello"))
				.hasStatus(HttpStatus.OK)
				.bodyJson()
				.extractingPath("$.message")
				.isEqualTo(HelloController.MESSAGE);
	}

}
