package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.ProgressReport;

public interface ProgressReportRepository extends JpaRepository<ProgressReport, Long> {
    Optional<ProgressReport> findByIdAndInternshipId(Long id, Long internshipId);
    List<ProgressReport> findByInternshipIdOrderByCreatedAtDesc(Long internshipId);
}
