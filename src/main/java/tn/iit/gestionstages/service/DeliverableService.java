package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Deliverable;
import tn.iit.gestionstages.service.command.DeliverableCommand;

/** Same ownership rule as {@link MilestoneService}. */
public interface DeliverableService {

    List<Deliverable> findByInternship(Long internshipId);

    Deliverable submit(Long internshipId, DeliverableCommand command);

    void delete(Long internshipId, Long deliverableId);
}
