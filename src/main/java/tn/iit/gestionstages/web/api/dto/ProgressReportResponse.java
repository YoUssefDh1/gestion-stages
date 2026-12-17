package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.domain.ProgressReport;

public record ProgressReportResponse(
        Long id, String content, int declaredProgress, LocalDateTime createdAt) {

    public static ProgressReportResponse from(ProgressReport report) {
        return new ProgressReportResponse(
                report.getId(), report.getContent(), report.getDeclaredProgress(), report.getCreatedAt());
    }
}
