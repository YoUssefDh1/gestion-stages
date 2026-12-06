package tn.iit.gestionstages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    List<Teacher> findAllByOrderByLastNameAscFirstNameAsc();
}
