package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.service.command.ProgressReportCommand;

public record ProgressReportRequest(
        @NotBlank(message = "Décrivez le travail réalisé") @Size(max = 2000) String content,
        @NotNull(message = "L'avancement est obligatoire")
        @Min(value = 0, message = "L'avancement doit être entre 0 et 100")
        @Max(value = 100, message = "L'avancement doit être entre 0 et 100") Integer declaredProgress) {

    public ProgressReportCommand toCommand() {
        return new ProgressReportCommand(content.trim(), declaredProgress);
    }
}
