package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignSupervisorForm {

    @NotNull(message = "Choisissez un enseignant")
    private Long teacherId;
}
