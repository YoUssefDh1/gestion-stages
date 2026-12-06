package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.service.command.DeliverableCommand;

@Getter
@Setter
public class DeliverableForm {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 150)
    private String title;

    @NotBlank(message = "Le lien est obligatoire")
    @Pattern(regexp = "https?://\\S+", message = "Le lien doit commencer par http:// ou https://")
    @Size(max = 500)
    private String url;

    @Size(max = 1000)
    private String description;

    public DeliverableCommand toCommand() {
        return new DeliverableCommand(title.trim(), url.trim(), description);
    }
}
