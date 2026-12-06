package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Optional supervisor comment when validating or rejecting a milestone. */
@Getter
@Setter
public class ReviewForm {

    @Size(max = 1000, message = "Commentaire trop long (1000 caractères max)")
    private String feedback;
}
