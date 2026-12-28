package in.sarthak.controller;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import in.sarthak.dto.TaskRequest;
import in.sarthak.models.Task;
import in.sarthak.services.TaskServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/tasks")
@Validated
@Tag(name = "Tasks", description = "Manage tasks belonging to the authenticated account")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication is required")
public class TaskApiController {

	private final TaskServices taskServices;

	public TaskApiController(TaskServices taskServices) {
		this.taskServices = taskServices;
	}

	@GetMapping
	@Operation(summary = "List tasks", description = "Searches task titles case-insensitively. Pages are zero-based; default size is 5 and default sort is id descending.")
	public Page<Task> getTasks(@Parameter(hidden = true) Principal principal,
			@Parameter(description = "Optional title search") @RequestParam(required = false) String q,
			@ParameterObject @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
		return taskServices.searchTasks(principal.getName(), q, pageable);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a task by ID")
	@ApiResponse(responseCode = "404", description = "Task not found for this account")
	public Task getTaskById(@Parameter(hidden = true) Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		return taskServices.getTaskById(principal.getName(), id);
	}

	@PostMapping
	@Operation(summary = "Create a new task", description = "The description is optional. New tasks start as pending.")
	@ApiResponse(responseCode = "201", description = "Task created")
	@ApiResponse(responseCode = "400", description = "Invalid task input")
	public ResponseEntity<Task> createTask(@Parameter(hidden = true) Principal principal, @Valid @RequestBody TaskRequest request) {
		Task task = taskServices.createTasks(principal.getName(), request.getTitle(), request.getDescription());
		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update a task title and description", description = "Replaces both fields; omit or send an empty description to clear it. Completion status is unchanged.")
	@ApiResponse(responseCode = "400", description = "Invalid task input")
	@ApiResponse(responseCode = "404", description = "Task not found for this account")
	public Task updateTask(@Parameter(hidden = true) Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id,
			@Valid @RequestBody TaskRequest request) {
		return taskServices.updateTask(principal.getName(), id, request.getTitle(), request.getDescription());
	}

	@PatchMapping("/{id}/toggle")
	@Operation(summary = "Toggle task completion status")
	@ApiResponse(responseCode = "404", description = "Task not found for this account")
	public Task toggleTask(@Parameter(hidden = true) Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		return taskServices.toggleTasks(principal.getName(), id);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a task")
	@ApiResponse(responseCode = "204", description = "Task deleted")
	@ApiResponse(responseCode = "404", description = "Task not found for this account")
	public ResponseEntity<Void> deleteTask(@Parameter(hidden = true) Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		taskServices.deleteTasks(principal.getName(), id);
		return ResponseEntity.noContent().build();
	}
}
