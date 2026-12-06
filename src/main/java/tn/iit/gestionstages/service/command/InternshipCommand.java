package tn.iit.gestionstages.service.command;

import java.time.LocalDate;
import tn.iit.gestionstages.domain.InternshipStatus;

/** {@code studentId} is only used on creation: an internship never changes student. */
public record InternshipCommand(String title, String description, LocalDate startDate, LocalDate endDate,
                                InternshipStatus status, Long studentId, Long companyId) {
}
