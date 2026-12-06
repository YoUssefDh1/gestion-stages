package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.ProgressReport;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.ProgressReportRepository;
import tn.iit.gestionstages.service.ProgressReportService;
import tn.iit.gestionstages.service.command.ProgressReportCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgressReportServiceImpl implements ProgressReportService {
    private final ProgressReportRepository progressReportRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProgressReport> findByInternship(Long internshipId) {
        return progressReportRepository.findByInternshipIdOrderByCreatedAtDesc(internshipId);
    }

    @Override
    public ProgressReport declare(Long internshipId, ProgressReportCommand command) {
        if (command.declaredProgress() < 0 || command.declaredProgress() > 100) {
            throw new BusinessRuleException("Le pourcentage d'avancement doit être compris entre 0 et 100.");
        }
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        ProgressReport report = new ProgressReport();
        report.setContent(command.content());
        report.setDeclaredProgress(command.declaredProgress());
        report.setInternship(internship);
        return progressReportRepository.save(report);
    }
}
