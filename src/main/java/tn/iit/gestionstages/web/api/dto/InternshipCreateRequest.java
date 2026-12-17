package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.service.command.InternshipCommand;

public record InternshipCreateRequest(
        @NotBlank(message = "Le sujet est obligatoire") @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @NotNull(message = "La date de début est obligatoire") LocalDate startDate,
        @NotNull(message = "La date de fin est obligatoire") LocalDate endDate,
        @NotNull InternshipStatus status,
        @NotNull(message = "L'étudiant est obligatoire") Long studentId,
        @NotNull(message = "L'entreprise est obligatoire") Long companyId) {

    @AssertTrue(message = "La date de fin doit être postérieure à la date de début")
    public boolean isPeriodValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public InternshipCommand toCommand() {
        return new InternshipCommand(title.trim(), description, startDate, endDate, status, studentId, companyId);
    }
}
