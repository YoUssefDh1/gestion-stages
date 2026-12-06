package tn.iit.gestionstages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.service.command.InternshipCommand;

public interface InternshipService {

    List<Internship> findAll();

    /** @throws tn.iit.gestionstages.exception.ResourceNotFoundException if absent */
    Internship findById(Long id);

    Optional<Internship> findByStudent(Long studentId);

    /** Internships of the students supervised by the given teacher. */
    List<Internship> findBySupervisor(Long teacherId);

    /**
     * Ownership guard used by the teacher space.
     *
     * @throws tn.iit.gestionstages.exception.ResourceNotFoundException if the internship does not exist
     *         or its student is not supervised by {@code teacherId}
     */
    Internship findSupervisedBy(Long internshipId, Long teacherId);

    /**
     * @throws tn.iit.gestionstages.exception.BusinessRuleException if the student already has an internship
     *         or the end date is before the start date
     */
    Internship create(InternshipCommand command);

    /** Updates everything except the student ({@code command.studentId()} is ignored). */
    Internship update(Long id, InternshipCommand command);

    void delete(Long id);
}
