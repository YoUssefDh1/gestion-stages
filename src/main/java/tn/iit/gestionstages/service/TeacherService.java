package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.service.command.TeacherCommand;

public interface TeacherService {

    List<Teacher> findAll();

    /** @throws tn.iit.gestionstages.exception.ResourceNotFoundException if absent */
    Teacher findById(Long id);

    /**
     * Creates the teacher and its TEACHER login account (username = email).
     *
     * @throws tn.iit.gestionstages.exception.BusinessRuleException if the email is taken
     */
    Teacher create(TeacherCommand command);

    Teacher update(Long id, TeacherCommand command);

    /** @throws tn.iit.gestionstages.exception.BusinessRuleException if the teacher still supervises students */
    void delete(Long id);
}
