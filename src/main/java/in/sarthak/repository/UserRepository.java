package in.sarthak.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.sarthak.models.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {
	Optional<AppUser> findByUsername(String username);
	boolean existsByUsername(String username);
}
