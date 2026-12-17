package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.domain.Observation;

public record ObservationResponse(
        Long id, String type, String typeLabel, String content, LocalDateTime createdAt) {

    public static ObservationResponse from(Observation observation) {
        return new ObservationResponse(
                observation.getId(),
                observation.getType().name(),
                observation.getType().getLabel(),
                observation.getContent(),
                observation.getCreatedAt());
    }
}
