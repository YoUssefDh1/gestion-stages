package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotNull;

public record AssignSupervisorRequest(
        @NotNull(message = "L'encadrant est obligatoire") Long teacherId) {
}
