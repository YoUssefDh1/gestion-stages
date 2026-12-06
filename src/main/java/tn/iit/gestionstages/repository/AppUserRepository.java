package tn.iit.gestionstages.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsernameIgnoreCase(String username);
    Optional<AppUser> findByStudentId(Long studentId);
    Optional<AppUser> findByTeacherId(Long teacherId);
    boolean existsByUsernameIgnoreCase(String username);
}
