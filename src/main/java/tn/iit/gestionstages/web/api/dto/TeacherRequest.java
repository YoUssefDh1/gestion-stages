package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.service.command.TeacherCommand;

public record TeacherRequest(
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 80) String firstName,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 80) String lastName,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide")
        @Size(max = 120) String email,
        @Size(max = 120) String department) {

    public TeacherCommand toCommand() {
        return new TeacherCommand(firstName.trim(), lastName.trim(), email.trim(), department);
    }
}
