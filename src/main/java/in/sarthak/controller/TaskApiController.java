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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import in.sarthak.dto.TaskRequest;
import in.sarthak.models.Task;
import in.sarthak.services.TaskServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/tasks")
@Validated
@Tag(name = "Tasks", description = "Manage todo tasks")
public class TaskApiController {

	private final TaskServices taskServices;

	public TaskApiController(TaskServices taskServices) {
		this.taskServices = taskServices;
	}

	@GetMapping
	@Operation(summary = "Get tasks with optional search and pagination")
	public Page<Task> getTasks(Principal principal,
			@RequestParam(required = false) String q,
			@PageableDefault(size = 5, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
		return taskServices.searchTasks(principal.getName(), q, pageable);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a task by ID")
	public Task getTaskById(Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		return taskServices.getTaskById(principal.getName(), id);
	}

	@PostMapping
	@Operation(summary = "Create a new task")
	public ResponseEntity<Task> createTask(Principal principal, @Valid @RequestBody TaskRequest request) {
		Task task = taskServices.createTasks(principal.getName(), request.getTitle());
		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	@PatchMapping("/{id}/toggle")
	@Operation(summary = "Toggle task completion status")
	public Task toggleTask(Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		return taskServices.toggleTasks(principal.getName(), id);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a task")
	public ResponseEntity<Void> deleteTask(Principal principal, @PathVariable @Positive(message = "Task id must be positive") Long id) {
		taskServices.deleteTasks(principal.getName(), id);
		return ResponseEntity.noContent().build();
	}
}
