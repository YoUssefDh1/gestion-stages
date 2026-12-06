package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Minutes entered when a meeting is marked as done. */
@Getter
@Setter
public class MeetingReportForm {

    @NotBlank(message = "Le compte rendu est obligatoire")
    @Size(max = 2000)
    private String summary;
}
