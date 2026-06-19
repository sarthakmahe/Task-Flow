package in.sarthak.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import in.sarthak.dto.AuthTokenResponse;
import in.sarthak.dto.CredentialsRequest;
import in.sarthak.services.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

	private final AuthService authService;

	public AuthApiController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthTokenResponse signup(@Valid @RequestBody CredentialsRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	public AuthTokenResponse login(@Valid @RequestBody CredentialsRequest request) {
		return authService.login(request);
	}
}
