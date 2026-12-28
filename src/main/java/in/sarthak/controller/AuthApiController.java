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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Create an account or obtain a JWT")
public class AuthApiController {

	private final AuthService authService;

	public AuthApiController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	@Operation(summary = "Create an account", description = "Registers a user and returns a bearer token.")
	@ApiResponse(responseCode = "201", description = "Account created")
	@ApiResponse(responseCode = "400", description = "Invalid credentials format")
	@ApiResponse(responseCode = "409", description = "Username already exists")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthTokenResponse signup(@Valid @RequestBody CredentialsRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	@Operation(summary = "Sign in", description = "Returns a bearer token for valid credentials.")
	@ApiResponse(responseCode = "200", description = "Signed in")
	@ApiResponse(responseCode = "400", description = "Invalid credentials format")
	public AuthTokenResponse login(@Valid @RequestBody CredentialsRequest request) {
		return authService.login(request);
	}
}
