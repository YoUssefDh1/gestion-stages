package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDate;
import java.util.List;
import tn.iit.gestionstages.domain.Internship;

public record InternshipDetailResponse(
        Long id,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String statusLabel,
        int validatedProgress,
        int latestDeclaredProgress,
        CompanySummaryResponse company,
        PersonSummary student,
        PersonSummary supervisor,
        List<MilestoneResponse> milestones,
        List<MeetingResponse> meetings,
        List<ObservationResponse> observations,
        List<ProgressReportResponse> progressReports,
        List<DeliverableResponse> deliverables) {

    public static InternshipDetailResponse from(Internship internship) {
        return new InternshipDetailResponse(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus().name(),
                internship.getStatus().getLabel(),
                internship.getValidatedProgress(),
                internship.getLatestDeclaredProgress(),
                CompanySummaryResponse.from(internship.getCompany()),
                PersonSummary.from(internship.getStudent()),
                PersonSummary.from(internship.getSupervisor()),
                internship.getMilestones().stream().map(MilestoneResponse::from).toList(),
                internship.getMeetings().stream().map(MeetingResponse::from).toList(),
                internship.getObservations().stream().map(ObservationResponse::from).toList(),
                internship.getProgressReports().stream().map(ProgressReportResponse::from).toList(),
                internship.getDeliverables().stream().map(DeliverableResponse::from).toList());
    }
}
