package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.Size;

public record ReviewRequest(@Size(max = 1000, message = "Commentaire trop long (1000 caractères max)")
                            String feedback) {
}
