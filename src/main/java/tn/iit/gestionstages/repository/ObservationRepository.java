package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
    Optional<Observation> findByIdAndInternshipId(Long id, Long internshipId);
    List<Observation> findByInternshipIdOrderByCreatedAtDesc(Long internshipId);
}
