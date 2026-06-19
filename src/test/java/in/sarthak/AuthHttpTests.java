package in.sarthak;

import static org.junit.jupiter.api.Assertions.*;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.url=jdbc:h2:mem:authhttp;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
		"spring.datasource.password=", "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop" })
@TestExecutionListeners(DependencyInjectionTestExecutionListener.class)
class AuthHttpTests {
	@Value("${local.server.port}") int port;
	private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager())
			.followRedirects(HttpClient.Redirect.NEVER).build();

	@Test
	void faviconDoesNotCreateASessionOrRedirectToLogin() throws Exception {
		var favicon = get("/favicon.ico");
		assertEquals(204, favicon.statusCode());
		assertTrue(favicon.headers().allValues("set-cookie").stream().noneMatch(value -> value.startsWith("JSESSIONID=")));
	}

	@Test
	void browserCanSignUpAddTaskSignOutAndSignIn() throws Exception {
		var signupPage = get("/auth/login?form=signup");
		var signup = post("/auth/signup", signupPage.body(), "username=alice&password=password123");
		assertEquals("/tasks", location(signup));
		var tasks = get("/tasks");
		assertEquals(200, tasks.statusCode());
		var add = post("/tasks", tasks.body(), "title=First+task");
		assertEquals("/tasks", location(add));
		var logout = post("/auth/logout", get("/tasks").body(), "");
		assertEquals("/auth/login", location(logout));
		var login = post("/auth/login", get("/auth/login").body(), "username=alice&password=password123");
		assertEquals("/tasks", location(login));
	}

	private HttpResponse<String> get(String path) throws Exception {
		return client.send(HttpRequest.newBuilder(uri(path)).GET().build(), HttpResponse.BodyHandlers.ofString());
	}

	private HttpResponse<String> post(String path, String page, String fields) throws Exception {
		var form = Pattern.compile("(?s)<form\\b[^>]*action=\"" + Pattern.quote(path) + "\"[^>]*>(.*?)</form>").matcher(page);
		assertTrue(form.find(), "Expected form for " + path);
		var matcher = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(form.group(1));
		StringBuilder body = new StringBuilder(fields);
		while (matcher.find()) {
			body.append("&_csrf=").append(URLEncoder.encode(matcher.group(1), StandardCharsets.UTF_8));
		}
		assertTrue(body.length() > fields.length(), "Expected CSRF token");
		return client.send(HttpRequest.newBuilder(uri(path)).header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(), HttpResponse.BodyHandlers.ofString());
	}

	private URI uri(String path) { return URI.create("http://localhost:" + port + path); }
	private String location(HttpResponse<String> response) {
		return URI.create(response.headers().firstValue("location").orElseThrow()).getPath();
	}
}
