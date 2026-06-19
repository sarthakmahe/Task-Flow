package in.sarthak.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import in.sarthak.dto.AuthTokenResponse;
import in.sarthak.dto.CredentialsRequest;
import in.sarthak.exception.UsernameAlreadyExistsException;
import in.sarthak.models.AppUser;
import in.sarthak.repository.UserRepository;
import in.sarthak.security.JwtService;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	public AuthTokenResponse register(CredentialsRequest request) {
		String username = request.getUsername().trim();
		if (userRepository.existsByUsername(username)) {
			throw new UsernameAlreadyExistsException();
		}
		AppUser user = new AppUser();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		userRepository.save(user);
		return tokenFor(username);
	}

	public AuthTokenResponse login(CredentialsRequest request) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword()));
			return tokenFor(authentication.getName());
		} catch (org.springframework.security.core.AuthenticationException ex) {
			throw new BadCredentialsException("Invalid username or password");
		}
	}

	private AuthTokenResponse tokenFor(String username) {
		return new AuthTokenResponse(jwtService.createToken(username), "Bearer", username);
	}
}
