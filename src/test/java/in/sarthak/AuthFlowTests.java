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
import in.sarthak.repository.TaskRepository;
import in.sarthak.services.TaskServices;
import in.sarthak.exception.TaskNotFoundException;
import org.springframework.data.domain.PageRequest;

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
	@Autowired TaskRepository taskRepository;
	@Autowired TaskServices taskServices;

	@Test
	void openApiDescribesTaskEditingAndBearerAuthentication() throws Exception {
		mvc.perform(get("/api-docs")).andExpect(status().isOk())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.paths['/api/tasks/{id}'].put.security[0].bearerAuth").isArray())
				.andExpect(jsonPath("$.components.schemas.TaskRequest.properties.description").exists())
				.andExpect(jsonPath("$.paths['/api/auth/signup'].post.responses['201']").exists());
	}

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
				.param("title", "First task").param("description", "Bring notes <and> coffee"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/tasks"));
		mvc.perform(post("/tasks").cookie(token).session(session(tasks)).param("_csrf", csrf(tasks))
				.param("title", "Task without description"))
				.andExpect(status().is3xxRedirection());
		mvc.perform(get("/tasks").cookie(token)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Bring notes &lt;and&gt; coffee")))
				.andExpect(content().string(containsString("Task without description")));
		var task = taskRepository.findByOwnerUsernameAndTitleContainingIgnoreCase("alice", "First task", PageRequest.of(0, 5)).getContent().get(0);
		mvc.perform(post("/tasks/{id}/edit", task.getId()).cookie(token).session(session(tasks)).param("_csrf", csrf(tasks))
				.param("title", "Updated task").param("description", "Updated details")
				.param("q", "Updated").param("sort", "oldest").param("page", "0"))
				.andExpect(redirectedUrl("/tasks?page=0&sort=oldest&q=Updated"));
		mvc.perform(get("/tasks").cookie(token)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Updated task")))
				.andExpect(content().string(containsString("Updated details")));
		mvc.perform(post("/tasks/{id}/edit", task.getId()).cookie(token).session(session(tasks)).param("_csrf", csrf(tasks))
				.param("title", "   ").param("description", "Should not save"))
				.andExpect(status().is3xxRedirection());
		assertEquals("Updated task", taskRepository.findById(task.getId()).orElseThrow().getTitle());
		assertThrows(TaskNotFoundException.class, () -> taskServices.updateTask("another-user", task.getId(), "No access", null));
		mvc.perform(put("/api/tasks/{id}", task.getId()).cookie(token).contentType("application/json")
				.content("{\"title\":\"API update\",\"description\":\"API details\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.title").value("API update"))
				.andExpect(jsonPath("$.description").value("API details"));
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
