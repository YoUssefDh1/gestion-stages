package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.service.command.ObservationCommand;

@Getter
@Setter
public class ObservationForm {

    @NotNull
    private ObservationType type = ObservationType.OBSERVATION;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 2000)
    private String content;

    public ObservationCommand toCommand() {
        return new ObservationCommand(type, content.trim());
    }
}
