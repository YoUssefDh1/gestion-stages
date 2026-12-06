package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Deliverable;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {
    Optional<Deliverable> findByIdAndInternshipId(Long id, Long internshipId);
    List<Deliverable> findByInternshipIdOrderBySubmittedAtDesc(Long internshipId);
}
