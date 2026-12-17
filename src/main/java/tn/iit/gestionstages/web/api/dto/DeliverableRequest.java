package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.service.command.DeliverableCommand;

public record DeliverableRequest(
        @NotBlank(message = "Le titre est obligatoire") @Size(max = 150) String title,
        @NotBlank(message = "Le lien est obligatoire")
        @Pattern(regexp = "https?://\\S+", message = "Le lien doit commencer par http:// ou https://")
        @Size(max = 500) String url,
        @Size(max = 1000) String description) {

    public DeliverableCommand toCommand() {
        return new DeliverableCommand(title.trim(), url.trim(), description);
    }
}
