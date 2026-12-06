package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Observation;
import tn.iit.gestionstages.service.command.ObservationCommand;

/** Same ownership rule as {@link MilestoneService}. */
public interface ObservationService {

    List<Observation> findByInternship(Long internshipId);

    Observation add(Long internshipId, ObservationCommand command);

    void delete(Long internshipId, Long observationId);
}
