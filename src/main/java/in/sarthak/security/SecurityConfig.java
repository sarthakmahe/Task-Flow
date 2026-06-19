package in.sarthak.security;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import in.sarthak.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	UserDetailsService userDetailsService(UserRepository userRepository) {
		return username -> userRepository.findByUsername(username)
				.map(user -> User.withUsername(user.getUsername()).password(user.getPassword()).authorities("USER").build())
				.orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter,
			DaoAuthenticationProvider authenticationProvider) throws Exception {
		// Load the token before Thymeleaf starts writing the page. This app has inline CSS
		// large enough to commit the response before its first form is processed.
		XorCsrfTokenRequestAttributeHandler csrfRequestHandler = new XorCsrfTokenRequestAttributeHandler();
		csrfRequestHandler.setCsrfRequestAttributeName(null);
		XorCsrfTokenRequestAttributeHandler deferredCsrfRequestHandler = new XorCsrfTokenRequestAttributeHandler();
		CsrfTokenRequestHandler tokenHandler = new CsrfTokenRequestHandler() {
			@Override
			public void handle(jakarta.servlet.http.HttpServletRequest request,
					jakarta.servlet.http.HttpServletResponse response,
					java.util.function.Supplier<org.springframework.security.web.csrf.CsrfToken> token) {
				String path = request.getServletPath();
				if (path.equals("/auth") || path.startsWith("/auth/") || path.equals("/tasks") || path.startsWith("/tasks/")) {
					csrfRequestHandler.handle(request, response, token);
				} else {
					deferredCsrfRequestHandler.handle(request, response, token);
				}
			}

			@Override
			public String resolveCsrfTokenValue(jakarta.servlet.http.HttpServletRequest request,
					org.springframework.security.web.csrf.CsrfToken token) {
				return csrfRequestHandler.resolveCsrfTokenValue(request, token);
			}
		};

		http
				.csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository())
						.csrfTokenRequestHandler(tokenHandler)
						.ignoringRequestMatchers("/api/**"))
				// Do not install session-authentication strategies: JWT authentication is rebuilt
				// on every request and must not clear the session's CSRF token each time.
				// Do not persist authentication in that CSRF session; the JWT is the sole source
				// of the current account on every request.
				.securityContext(context -> context.securityContextRepository(new NullSecurityContextRepository()))
				.authenticationProvider(authenticationProvider)
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/favicon.ico", "/auth/**", "/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**").permitAll()
						.anyRequest().authenticated())
				.formLogin(form -> form.disable())
				.logout(logout -> logout.disable())
				.exceptionHandling(exceptions -> exceptions
						.authenticationEntryPoint(this::commenceAuthentication)
						.accessDeniedHandler(this::handleAccessDenied))
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	private void commenceAuthentication(jakarta.servlet.http.HttpServletRequest request,
			jakarta.servlet.http.HttpServletResponse response,
			org.springframework.security.core.AuthenticationException exception) throws IOException {
		if (request.getRequestURI().startsWith("/api/")) {
			response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"Authentication is required\"}");
			return;
		}
		response.sendRedirect("/auth/login");
	}

	private void handleAccessDenied(jakarta.servlet.http.HttpServletRequest request,
			jakarta.servlet.http.HttpServletResponse response,
			org.springframework.security.access.AccessDeniedException exception) throws IOException {
		if (request.getRequestURI().startsWith("/api/")) {
			response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"Access denied\"}");
			return;
		}
		if (exception instanceof org.springframework.security.web.csrf.CsrfException) {
			response.sendRedirect(request.getContextPath() + "/auth/login?error=expired");
			return;
		}
		response.sendRedirect("/auth/login");
	}
}
