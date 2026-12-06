package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.service.command.InternshipCommand;

@Getter
@Setter
public class InternshipForm {

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "La date de fin est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotNull
    private InternshipStatus status = InternshipStatus.PLANNED;

    /** Required on creation only; the student of an existing internship cannot change. */
    private Long studentId;

    @NotNull(message = "L'entreprise est obligatoire")
    private Long companyId;

    public static InternshipForm from(Internship internship) {
        InternshipForm form = new InternshipForm();
        form.setTitle(internship.getTitle());
        form.setDescription(internship.getDescription());
        form.setStartDate(internship.getStartDate());
        form.setEndDate(internship.getEndDate());
        form.setStatus(internship.getStatus());
        form.setStudentId(internship.getStudent().getId());
        form.setCompanyId(internship.getCompany().getId());
        return form;
    }

    @AssertTrue(message = "La date de fin doit être postérieure à la date de début")
    public boolean isPeriodValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public InternshipCommand toCommand() {
        return new InternshipCommand(title.trim(), description, startDate, endDate, status, studentId, companyId);
    }
}
