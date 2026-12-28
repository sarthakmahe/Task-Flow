package in.sarthak.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TaskRequest {

	@NotBlank(message = "Title is required")
	@Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
	@Schema(description = "Required task title; cannot be blank", example = "Buy groceries", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 200)
	private String title;

	@Size(max = 2000, message = "Description must be at most 2000 characters")
	@Schema(description = "Optional details. Omit or leave blank to clear on update.", example = "Milk, bread, and coffee", maxLength = 2000)
	private String description;

	public String getDescription() { return description; }

	public void setDescription(String description) { this.description = description; }

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}
}
