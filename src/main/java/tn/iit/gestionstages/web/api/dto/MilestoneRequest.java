package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestionstages.service.command.MilestoneCommand;

public record MilestoneRequest(
        @NotBlank(message = "Le titre de l'étape est obligatoire") @Size(max = 150) String title,
        @Size(max = 1000) String description,
        LocalDate dueDate) {

    public MilestoneCommand toCommand() {
        return new MilestoneCommand(title.trim(), description, dueDate);
    }
}
