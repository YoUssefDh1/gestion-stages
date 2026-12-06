package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.Observation;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.command.ObservationCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class ObservationServiceImpl implements ObservationService {
    private final ObservationRepository observationRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findByInternship(Long internshipId) {
        return observationRepository.findByInternshipIdOrderByCreatedAtDesc(internshipId);
    }

    @Override
    public Observation add(Long internshipId, ObservationCommand command) {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        Observation observation = new Observation();
        observation.setType(command.type());
        observation.setContent(command.content());
        observation.setInternship(internship);
        return observationRepository.save(observation);
    }

    @Override
    public void delete(Long internshipId, Long observationId) {
        Observation observation = observationRepository.findByIdAndInternshipId(observationId, internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        observationRepository.delete(observation);
    }
}
