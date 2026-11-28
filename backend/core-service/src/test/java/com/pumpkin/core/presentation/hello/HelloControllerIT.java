package com.pumpkin.core.presentation.hello;

import static org.assertj.core.api.Assertions.assertThat;

import com.pumpkin.core.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Integration test: the full application on a random port, PostgreSQL in Testcontainers,
 * the endpoint called over real HTTP.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class HelloControllerIT {

	@Autowired
	private RestTestClient client;

	@Test
	void returnsHelloMessage() {
		HelloResponse response = client.get().uri("/api/hello")
				.exchange()
				.expectStatus().isOk()
				.expectBody(HelloResponse.class)
				.returnResult()
				.getResponseBody();

		assertThat(response).isEqualTo(new HelloResponse(HelloController.MESSAGE));
	}

}
