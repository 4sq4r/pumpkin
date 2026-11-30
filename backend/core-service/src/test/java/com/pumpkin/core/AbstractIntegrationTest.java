package com.pumpkin.core;

import com.pumpkin.core.model.dto.AuthenticationDTO;
import com.pumpkin.core.model.dto.CategoryDTO;
import com.pumpkin.core.model.dto.OfferingDTO;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.MultiValueMap;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class AbstractIntegrationTest {

	private static final HttpClient HTTP = HttpClient.newHttpClient();

	private static final String MANAGER_EMAIL = "manager@pumpkin.test";

	@Autowired
	protected RestTestClient anonymousClient;

	protected RestTestClient client;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void prepareAuthenticatedClient() {
		jdbcTemplate.execute("TRUNCATE offering_photos, offerings, categories, users");
		String token = registerUser(MANAGER_EMAIL, "PROVIDER").getToken();
		client = anonymousClient.mutate().defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token).build();
	}

	protected AuthenticationDTO registerUser(String email, String role) {
		return registration(email, role).expectStatus()
			.isCreated()
			.expectBody(AuthenticationDTO.class)
			.returnResult()
			.getResponseBody();
	}

	protected RestTestClient.ResponseSpec registration(String email, String role) {
		return anonymousClient.post()
			.uri("/api/users/registration")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", "Anna", "email", email, "phone", "+7 700 000 00 00", "password", "secret-password",
					"role", role))
			.exchange();
	}

	protected CategoryDTO createCategory(String name) {
		return client.post()
			.uri("/api/categories")
			.contentType(MediaType.APPLICATION_JSON)
			.body(Map.of("name", name, "description", name + " description"))
			.exchange()
			.expectStatus()
			.isCreated()
			.expectBody(CategoryDTO.class)
			.returnResult()
			.getResponseBody();
	}

	protected OfferingDTO createOffering(UUID categoryId, String name, String price) {
		return client.post()
			.uri("/api/offerings")
			.contentType(MediaType.APPLICATION_JSON)
			.body(offeringRequest(categoryId, name, price))
			.exchange()
			.expectStatus()
			.isCreated()
			.expectBody(OfferingDTO.class)
			.returnResult()
			.getResponseBody();
	}

	protected static Map<String, Object> offeringRequest(UUID categoryId, String name, String price) {
		Map<String, Object> request = new HashMap<>();
		request.put("categoryId", categoryId);
		request.put("name", name);
		request.put("description", name + " description");
		request.put("price", new BigDecimal(price));
		return request;
	}

	protected static MultiValueMap<String, HttpEntity<?>> photoForm(byte[] content) {
		MultipartBodyBuilder form = new MultipartBodyBuilder();
		form.part("file", new ByteArrayResource(content)).filename("photo.png").contentType(MediaType.IMAGE_PNG);
		return form.build();
	}

	protected static HttpResponse<byte[]> download(String url) {
		try {
			return HTTP.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofByteArray());
		}
		catch (IOException e) {
			throw new IllegalStateException("Unable to download " + url, e);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while downloading " + url, e);
		}
	}

	protected static boolean isPubliclyAvailable(String url) {
		return download(url).statusCode() == HttpStatus.OK.value();
	}

}
