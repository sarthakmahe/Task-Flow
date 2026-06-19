package in.sarthak.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.sarthak.models.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

	Page<Task> findByOwnerUsername(String username, Pageable pageable);

	Page<Task> findByOwnerUsernameAndTitleContainingIgnoreCase(String username, String title, Pageable pageable);

	Optional<Task> findByIdAndOwnerUsername(Long id, String username);

	long countByOwnerUsername(String username);

	long countByOwnerUsernameAndCompleted(String username, boolean completed);
}
