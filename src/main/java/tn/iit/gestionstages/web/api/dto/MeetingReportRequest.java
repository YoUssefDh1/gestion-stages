package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MeetingReportRequest(
        @NotBlank(message = "Le compte rendu est obligatoire") @Size(max = 2000) String summary) {
}
