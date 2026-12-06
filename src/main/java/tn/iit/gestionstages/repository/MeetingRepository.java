package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Meeting;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    Optional<Meeting> findByIdAndInternshipId(Long id, Long internshipId);
    List<Meeting> findByInternshipIdOrderByScheduledAtDesc(Long internshipId);
}
