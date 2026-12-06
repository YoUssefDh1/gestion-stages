package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.service.command.StudentCommand;

public interface StudentService {

    List<Student> findAll();

    /** @throws tn.iit.gestionstages.exception.ResourceNotFoundException if absent */
    Student findById(Long id);

    List<Student> findBySupervisor(Long teacherId);

    /** Students that have no internship yet (used when creating an internship). */
    List<Student> findWithoutInternship();

    /**
     * Creates the student and its STUDENT login account (username = email).
     *
     * @throws tn.iit.gestionstages.exception.BusinessRuleException if email or student number is taken
     */
    Student create(StudentCommand command);

    Student update(Long id, StudentCommand command);

    /** Deletes the student, its internship (with all follow-up data) and its login account. */
    void delete(Long id);

    Student assignSupervisor(Long studentId, Long teacherId);

    Student removeSupervisor(Long studentId);
}
