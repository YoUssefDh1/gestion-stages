package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Deliverable;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.DeliverableRepository;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.service.DeliverableService;
import tn.iit.gestionstages.service.command.DeliverableCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class DeliverableServiceImpl implements DeliverableService {
    private final DeliverableRepository deliverableRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Deliverable> findByInternship(Long internshipId) {
        return deliverableRepository.findByInternshipIdOrderBySubmittedAtDesc(internshipId);
    }

    @Override
    public Deliverable submit(Long internshipId, DeliverableCommand command) {
        if (command.url() == null
                || !(command.url().startsWith("http://") || command.url().startsWith("https://"))) {
            throw new BusinessRuleException("L'URL du livrable doit commencer par http:// ou https://.");
        }
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle(command.title());
        deliverable.setUrl(command.url());
        deliverable.setDescription(command.description());
        deliverable.setInternship(internship);
        return deliverableRepository.save(deliverable);
    }

    @Override
    public void delete(Long internshipId, Long deliverableId) {
        Deliverable deliverable = deliverableRepository.findByIdAndInternshipId(deliverableId, internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", deliverableId));
        deliverableRepository.delete(deliverable);
    }
}
