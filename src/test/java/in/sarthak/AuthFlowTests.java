package in.sarthak;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import jakarta.servlet.http.Cookie;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:authflow;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa", "spring.datasource.password=",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop" })
@AutoConfigureMockMvc
@TestExecutionListeners(DependencyInjectionTestExecutionListener.class)
class AuthFlowTests {
	@Autowired MockMvc mvc;

	@Test
	void expiredFormShowsHelpfulError() throws Exception {
		mvc.perform(post("/auth/login").param("username", "alice").param("password", "password123"))
				.andExpect(redirectedUrl("/auth/login?error=expired"));
		mvc.perform(get("/auth/login").param("error", "expired"))
				.andExpect(content().string(containsString("Your form expired")));
	}

	@Test
	void signupSignoutAndLoginUsingRenderedForms() throws Exception {
		MvcResult signupPage = mvc.perform(get("/auth/login").param("form", "signup"))
				.andExpect(status().isOk()).andReturn();
		MvcResult signup = mvc.perform(post("/auth/signup")
				.session(session(signupPage)).param("_csrf", csrf(signupPage))
				.param("username", "alice").param("password", "password123"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/tasks")).andReturn();
		Cookie token = signup.getResponse().getCookie("TASKFLOW_TOKEN");
		assertNotNull(token);
		MvcResult tasks = mvc.perform(get("/tasks").cookie(token)).andExpect(status().isOk()).andReturn();
		mvc.perform(post("/tasks").cookie(token).session(session(tasks)).param("_csrf", csrf(tasks))
				.param("title", "First task"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/tasks"));
		MvcResult logout = mvc.perform(post("/auth/logout").cookie(token).session(session(tasks))
				.param("_csrf", csrf(tasks))).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/auth/login")).andReturn();
		assertEquals(0, logout.getResponse().getCookie("TASKFLOW_TOKEN").getMaxAge());
		MvcResult loginPage = mvc.perform(get("/auth/login").session((MockHttpSession) logout.getRequest().getSession()))
				.andExpect(status().isOk()).andReturn();
		mvc.perform(post("/auth/login").session(session(loginPage)).param("_csrf", csrf(loginPage))
				.param("username", "alice").param("password", "password123"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/tasks"));
	}

	private MockHttpSession session(MvcResult result) {
		return (MockHttpSession) result.getRequest().getSession(false);
	}

	private String csrf(MvcResult result) throws Exception {
		var matcher = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(result.getResponse().getContentAsString());
		assertTrue(matcher.find(), "Expected a CSRF token in the rendered page");
		return matcher.group(1);
	}
}
