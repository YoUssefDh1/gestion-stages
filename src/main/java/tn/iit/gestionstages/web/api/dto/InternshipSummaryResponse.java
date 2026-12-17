package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDate;
import tn.iit.gestionstages.domain.Internship;

public record InternshipSummaryResponse(
        Long id,
        String title,
        String status,
        String statusLabel,
        String companyName,
        LocalDate startDate,
        LocalDate endDate) {

    public static InternshipSummaryResponse from(Internship internship) {
        return new InternshipSummaryResponse(
                internship.getId(),
                internship.getTitle(),
                internship.getStatus().name(),
                internship.getStatus().getLabel(),
                internship.getCompany().getName(),
                internship.getStartDate(),
                internship.getEndDate());
    }
}
