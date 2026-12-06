package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Milestone;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    Optional<Milestone> findByIdAndInternshipId(Long id, Long internshipId);
    List<Milestone> findByInternshipIdOrderByDueDateAsc(Long internshipId);
}
