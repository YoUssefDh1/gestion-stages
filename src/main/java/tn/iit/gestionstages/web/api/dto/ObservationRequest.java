package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.service.command.ObservationCommand;

public record ObservationRequest(
        @NotNull ObservationType type,
        @NotBlank(message = "Le contenu est obligatoire") @Size(max = 2000) String content) {

    public ObservationCommand toCommand() {
        return new ObservationCommand(type, content.trim());
    }
}
