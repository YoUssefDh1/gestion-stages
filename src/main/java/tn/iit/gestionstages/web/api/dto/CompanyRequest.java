package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.service.command.CompanyCommand;

public record CompanyRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 120) String name,
        @Size(max = 80) String sector,
        @Size(max = 200) String address,
        @Size(max = 80) String city,
        @Size(max = 120) String contactName,
        @Email(message = "Email invalide") @Size(max = 120) String contactEmail,
        @Size(max = 30) String contactPhone) {

    public CompanyCommand toCommand() {
        return new CompanyCommand(name.trim(), sector, address, city, contactName, contactEmail, contactPhone);
    }
}
