package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.Milestone;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.MilestoneRepository;
import tn.iit.gestionstages.service.MilestoneService;
import tn.iit.gestionstages.service.command.MilestoneCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class MilestoneServiceImpl implements MilestoneService {
    private final MilestoneRepository milestoneRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Milestone> findByInternship(Long internshipId) {
        return milestoneRepository.findByInternshipIdOrderByDueDateAsc(internshipId);
    }

    @Override
    public Milestone create(Long internshipId, MilestoneCommand command) {
        Internship internship = requireInternship(internshipId);
        Milestone milestone = new Milestone();
        milestone.setTitle(command.title());
        milestone.setDescription(command.description());
        milestone.setDueDate(command.dueDate());
        milestone.setInternship(internship);
        internship.getMilestones().add(milestone);
        return milestoneRepository.save(milestone);
    }

    @Override
    public Milestone validate(Long internshipId, Long milestoneId, String feedback) {
        Milestone milestone = requireChild(internshipId, milestoneId);
        milestone.validate(feedback);
        return milestoneRepository.save(milestone);
    }

    @Override
    public Milestone reject(Long internshipId, Long milestoneId, String feedback) {
        Milestone milestone = requireChild(internshipId, milestoneId);
        milestone.reject(feedback);
        return milestoneRepository.save(milestone);
    }

    @Override
    public void delete(Long internshipId, Long milestoneId) {
        Milestone milestone = requireChild(internshipId, milestoneId);
        milestoneRepository.delete(milestone);
    }

    private Internship requireInternship(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
    }

    private Milestone requireChild(Long internshipId, Long milestoneId) {
        return milestoneRepository.findByIdAndInternshipId(milestoneId, internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", milestoneId));
    }
}
