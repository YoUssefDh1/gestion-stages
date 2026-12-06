package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.service.command.ProgressReportCommand;

@Getter
@Setter
public class ProgressReportForm {

    @NotBlank(message = "Décrivez le travail réalisé")
    @Size(max = 2000)
    private String content;

    @NotNull(message = "L'avancement est obligatoire")
    @Min(value = 0, message = "L'avancement doit être entre 0 et 100")
    @Max(value = 100, message = "L'avancement doit être entre 0 et 100")
    private Integer declaredProgress;

    public ProgressReportCommand toCommand() {
        return new ProgressReportCommand(content.trim(), declaredProgress);
    }
}
