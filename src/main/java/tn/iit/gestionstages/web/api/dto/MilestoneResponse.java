package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import tn.iit.gestionstages.domain.Milestone;

public record MilestoneResponse(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        String status,
        String statusLabel,
        String feedback,
        LocalDateTime reviewedAt) {

    public static MilestoneResponse from(Milestone milestone) {
        return new MilestoneResponse(
                milestone.getId(),
                milestone.getTitle(),
                milestone.getDescription(),
                milestone.getDueDate(),
                milestone.getStatus().name(),
                milestone.getStatus().getLabel(),
                milestone.getFeedback(),
                milestone.getReviewedAt());
    }
}
