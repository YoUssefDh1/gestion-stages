package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Milestone;
import tn.iit.gestionstages.service.command.MilestoneCommand;

/**
 * Every method taking an {@code internshipId} and a child id throws
 * {@link tn.iit.gestionstages.exception.ResourceNotFoundException} when the child does not belong to that internship.
 */
public interface MilestoneService {

    List<Milestone> findByInternship(Long internshipId);

    Milestone create(Long internshipId, MilestoneCommand command);

    Milestone validate(Long internshipId, Long milestoneId, String feedback);

    Milestone reject(Long internshipId, Long milestoneId, String feedback);

    void delete(Long internshipId, Long milestoneId);
}
