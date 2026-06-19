package in.sarthak.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import in.sarthak.dto.AuthTokenResponse;
import in.sarthak.dto.CredentialsRequest;
import in.sarthak.exception.UsernameAlreadyExistsException;
import in.sarthak.security.JwtAuthenticationFilter;
import in.sarthak.security.JwtService;
import in.sarthak.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;
	private final JwtService jwtService;
	private final boolean secureCookie;

	public AuthController(AuthService authService, JwtService jwtService,
			@Value("${app.jwt.cookie-secure:false}") boolean secureCookie) {
		this.authService = authService;
		this.jwtService = jwtService;
		this.secureCookie = secureCookie;
	}

	@GetMapping({"", "/login"})
	public String loginPage(@RequestParam(defaultValue = "login") String form,
			@RequestParam(required = false) String error, Model model) {
		model.addAttribute("activeForm", "signup".equals(form) ? "signup" : "login");
		if ("expired".equals(error)) {
			model.addAttribute("authError", "Your form expired. Please enter your details and try again.");
		}
		return "auth";
	}

	@PostMapping("/login")
	public String login(@Valid @ModelAttribute CredentialsRequest credentials, BindingResult errors,
			HttpServletRequest request, HttpServletResponse response, Model model) {
		if (errors.hasErrors()) {
			return renderAuth(model, "login", "Enter a valid username and password");
		}
		try {
			AuthTokenResponse token = authService.login(credentials);
			clearPreviousAuthentication(request);
			setTokenCookie(response, token);
			return "redirect:/tasks";
		} catch (org.springframework.security.core.AuthenticationException ex) {
			return renderAuth(model, "login", "Invalid username or password");
		}
	}

	@PostMapping("/signup")
	public String signup(@Valid @ModelAttribute CredentialsRequest credentials, BindingResult errors,
			HttpServletRequest request, HttpServletResponse response, Model model) {
		if (errors.hasErrors()) {
			return renderAuth(model, "signup", "Use a 3–50 character username and an 8+ character password");
		}
		try {
			AuthTokenResponse token = authService.register(credentials);
			clearPreviousAuthentication(request);
			setTokenCookie(response, token);
			return "redirect:/tasks";
		} catch (UsernameAlreadyExistsException ex) {
			return renderAuth(model, "signup", ex.getMessage());
		}
	}

	@PostMapping("/logout")
	public String logout(HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
		clearPreviousAuthentication(request);
		ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.TOKEN_COOKIE, "")
				.httpOnly(true).secure(secureCookie).sameSite("Strict").path("/").maxAge(0).build();
		response.addHeader("Set-Cookie", cookie.toString());
		redirectAttributes.addFlashAttribute("authMessage", "You have been signed out");
		return "redirect:/auth/login";
	}

	private String renderAuth(Model model, String activeForm, String error) {
		model.addAttribute("activeForm", activeForm);
		model.addAttribute("authError", error);
		return "auth";
	}

	private void clearPreviousAuthentication(HttpServletRequest request) {
		SecurityContextHolder.clearContext();
		if (request.getSession(false) != null) {
			request.getSession(false).invalidate();
		}
	}

	private void setTokenCookie(HttpServletResponse response, AuthTokenResponse token) {
		ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.TOKEN_COOKIE, token.token())
				.httpOnly(true).secure(secureCookie).sameSite("Strict").path("/")
				.maxAge(jwtService.getExpirationSeconds()).build();
		response.addHeader("Set-Cookie", cookie.toString());
	}
}
