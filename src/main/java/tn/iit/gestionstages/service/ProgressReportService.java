package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.ProgressReport;
import tn.iit.gestionstages.service.command.ProgressReportCommand;

public interface ProgressReportService {

    List<ProgressReport> findByInternship(Long internshipId);

    /** @throws tn.iit.gestionstages.exception.BusinessRuleException if progress is outside 0..100 */
    ProgressReport declare(Long internshipId, ProgressReportCommand command);
}
