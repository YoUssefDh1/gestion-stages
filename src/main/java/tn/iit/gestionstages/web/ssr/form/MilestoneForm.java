package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import tn.iit.gestionstages.service.command.MilestoneCommand;

@Getter
@Setter
public class MilestoneForm {

    @NotBlank(message = "Le titre de l'étape est obligatoire")
    @Size(max = 150)
    private String title;

    @Size(max = 1000)
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public MilestoneCommand toCommand() {
        return new MilestoneCommand(title.trim(), description, dueDate);
    }
}
