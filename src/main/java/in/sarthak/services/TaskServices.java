package in.sarthak.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import in.sarthak.models.Task;
import in.sarthak.models.AppUser;
import in.sarthak.repository.UserRepository;
import in.sarthak.repository.TaskRepository;
import in.sarthak.exception.TaskNotFoundException;

@Service
public class TaskServices {

	private final TaskRepository taskRepository;
	private final UserRepository userRepository;

	public TaskServices(TaskRepository taskRepository, UserRepository userRepository) {
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
	}

	public Page<Task> searchTasks(String username, String keyword, Pageable pageable) {
		if (keyword == null || keyword.isBlank()) {
			return taskRepository.findByOwnerUsername(username, pageable);
		}
		return taskRepository.findByOwnerUsernameAndTitleContainingIgnoreCase(username, keyword.trim(), pageable);
	}

	public Task createTasks(String username, String title, String description) {
		AppUser owner = userRepository.findByUsername(username)
				.orElseThrow(() -> new TaskNotFoundException("Account not found"));
		Task task = new Task();
		task.setTitle(title.trim());
		task.setDescription(description == null || description.isBlank() ? null : description.trim());
		task.setCompleted(false);
		task.setOwner(owner);
		return taskRepository.save(task);
	}

	public Task updateTask(String username, Long id, String title, String description) {
		Task task = findOwnedTask(username, id);
		task.setTitle(title.trim());
		task.setDescription(description == null || description.isBlank() ? null : description.trim());
		return taskRepository.save(task);
	}

	public void deleteTasks(String username, Long id) {
		taskRepository.delete(findOwnedTask(username, id));
	}

	public Task toggleTasks(String username, Long id) {
		Task task = findOwnedTask(username, id);
		task.setCompleted(!task.isCompleted());
		return taskRepository.save(task);
	}

	public Task getTaskById(String username, Long id) {
		return findOwnedTask(username, id);
	}

	public long countAll(String username) {
		return taskRepository.countByOwnerUsername(username);
	}

	public long countCompleted(String username) {
		return taskRepository.countByOwnerUsernameAndCompleted(username, true);
	}

	public long countPending(String username) {
		return taskRepository.countByOwnerUsernameAndCompleted(username, false);
	}

	private Task findOwnedTask(String username, Long id) {
		return taskRepository.findByIdAndOwnerUsername(id, username)
				.orElseThrow(() -> new TaskNotFoundException("Task not found"));
	}
}
