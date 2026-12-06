package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.service.command.TeacherCommand;

@Getter
@Setter
public class TeacherForm {

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80)
    private String lastName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    @Size(max = 120)
    private String email;

    @Size(max = 120)
    private String department;

    public static TeacherForm from(Teacher teacher) {
        TeacherForm form = new TeacherForm();
        form.setFirstName(teacher.getFirstName());
        form.setLastName(teacher.getLastName());
        form.setEmail(teacher.getEmail());
        form.setDepartment(teacher.getDepartment());
        return form;
    }

    public TeacherCommand toCommand() {
        return new TeacherCommand(firstName.trim(), lastName.trim(), email.trim(), department);
    }
}
