package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.domain.Deliverable;

public record DeliverableResponse(
        Long id, String title, String url, String description, LocalDateTime submittedAt) {

    public static DeliverableResponse from(Deliverable deliverable) {
        return new DeliverableResponse(
                deliverable.getId(),
                deliverable.getTitle(),
                deliverable.getUrl(),
                deliverable.getDescription(),
                deliverable.getSubmittedAt());
    }
}
