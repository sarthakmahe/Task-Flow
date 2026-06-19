package in.sarthak;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import in.sarthak.controller.AuthController;
import in.sarthak.dto.AuthTokenResponse;
import in.sarthak.dto.CredentialsRequest;
import in.sarthak.exception.UsernameAlreadyExistsException;
import in.sarthak.security.JwtService;
import in.sarthak.services.AuthService;

class AuthControllerTests {
	private final StubAuthService service = new StubAuthService();
	private final JwtService jwt = new JwtService("Qm91bmRhcmluZ0JlYXJzVG9rZW5TaWduaW5nS2V5MDEyMzQ1Njc4OQ==", 3600000);
	private final AuthController controller = new AuthController(service, jwt, false);
	private final CredentialsRequest credentials = new CredentialsRequest();

	@Test
	void failedLoginKeepsSessionForRetry() {
		var request = new MockHttpServletRequest();
		var session = (MockHttpSession) request.getSession();
		var model = new ExtendedModelMap();
		service.loginFailure = true;

		assertEquals("auth", controller.login(credentials, errors(), request, new MockHttpServletResponse(), model));
		assertFalse(session.isInvalid());
		assertEquals("Invalid username or password", model.get("authError"));
	}

	@Test
	void duplicateSignupKeepsSessionForRetry() {
		var request = new MockHttpServletRequest();
		var session = (MockHttpSession) request.getSession();
		service.signupFailure = true;

		assertEquals("auth", controller.signup(credentials, errors(), request, new MockHttpServletResponse(), new ExtendedModelMap()));
		assertFalse(session.isInvalid());
	}

	@Test
	void successfulLoginRotatesSessionAndSetsCookie() {
		var request = new MockHttpServletRequest();
		var session = (MockHttpSession) request.getSession();
		var response = new MockHttpServletResponse();

		assertEquals("redirect:/tasks", controller.login(credentials, errors(), request, response, new ExtendedModelMap()));
		assertTrue(session.isInvalid());
		assertTrue(response.getHeader("Set-Cookie").contains("TASKFLOW_TOKEN=token"));
	}

	private BeanPropertyBindingResult errors() {
		return new BeanPropertyBindingResult(credentials, "credentials");
	}

	private static class StubAuthService extends AuthService {
		boolean loginFailure;
		boolean signupFailure;

		StubAuthService() { super(null, null, null, null); }

		@Override
		public AuthTokenResponse login(CredentialsRequest request) {
			if (loginFailure) throw new BadCredentialsException("invalid");
			return new AuthTokenResponse("token", "Bearer", "user");
		}

		@Override
		public AuthTokenResponse register(CredentialsRequest request) {
			if (signupFailure) throw new UsernameAlreadyExistsException();
			return new AuthTokenResponse("token", "Bearer", "user");
		}
	}
}
