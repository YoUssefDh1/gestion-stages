package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.service.command.CompanyCommand;

@Getter
@Setter
public class CompanyForm {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 120)
    private String name;

    @Size(max = 80)
    private String sector;

    @Size(max = 200)
    private String address;

    @Size(max = 80)
    private String city;

    @Size(max = 120)
    private String contactName;

    @Email(message = "Email invalide")
    @Size(max = 120)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;

    public static CompanyForm from(Company company) {
        CompanyForm form = new CompanyForm();
        form.setName(company.getName());
        form.setSector(company.getSector());
        form.setAddress(company.getAddress());
        form.setCity(company.getCity());
        form.setContactName(company.getContactName());
        form.setContactEmail(company.getContactEmail());
        form.setContactPhone(company.getContactPhone());
        return form;
    }

    public CompanyCommand toCommand() {
        return new CompanyCommand(name.trim(), sector, address, city, contactName, contactEmail, contactPhone);
    }
}
