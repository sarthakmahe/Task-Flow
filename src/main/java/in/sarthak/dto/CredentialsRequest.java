package in.sarthak.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CredentialsRequest {

	@NotBlank(message = "Username is required")
	@Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
	@Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "Username may contain letters, numbers, dots, hyphens, and underscores only")
	@Schema(example = "alex", description = "3-50 letters, numbers, dots, dashes or underscores", requiredMode = Schema.RequiredMode.REQUIRED)
	private String username;

	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
	@Schema(example = "example-password", description = "8-72 characters", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
	private String password;

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
