package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.service.command.StudentCommand;

@Getter
@Setter
public class StudentForm {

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

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 30)
    private String studentNumber;

    @Size(max = 80)
    private String program;

    public static StudentForm from(Student student) {
        StudentForm form = new StudentForm();
        form.setFirstName(student.getFirstName());
        form.setLastName(student.getLastName());
        form.setEmail(student.getEmail());
        form.setStudentNumber(student.getStudentNumber());
        form.setProgram(student.getProgram());
        return form;
    }

    public StudentCommand toCommand() {
        return new StudentCommand(firstName.trim(), lastName.trim(), email.trim(), studentNumber.trim(), program);
    }
}
