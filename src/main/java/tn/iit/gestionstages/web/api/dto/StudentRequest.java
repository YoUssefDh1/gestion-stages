package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.service.command.StudentCommand;

public record StudentRequest(
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 80) String firstName,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 80) String lastName,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide")
        @Size(max = 120) String email,
        @NotBlank(message = "Le matricule est obligatoire") @Size(max = 30) String studentNumber,
        @Size(max = 80) String program) {

    public StudentCommand toCommand() {
        return new StudentCommand(firstName.trim(), lastName.trim(), email.trim(), studentNumber.trim(), program);
    }
}
