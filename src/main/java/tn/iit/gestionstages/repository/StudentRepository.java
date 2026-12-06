package tn.iit.gestionstages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.gestionstages.domain.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByStudentNumber(String studentNumber);
    boolean existsByStudentNumberAndIdNot(String studentNumber, Long id);
    List<Student> findAllByOrderByLastNameAscFirstNameAsc();
    List<Student> findBySupervisorIdOrderByLastNameAsc(Long supervisorId);

    @Query("select s from Student s where not exists (select i from Internship i where i.student = s)")
    List<Student> findStudentsWithoutInternship();

    long countBySupervisorIsNull();
}
