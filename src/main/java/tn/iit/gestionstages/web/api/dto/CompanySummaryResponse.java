package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Company;

public record CompanySummaryResponse(Long id, String name, String sector, String city) {

    public static CompanySummaryResponse from(Company company) {
        return new CompanySummaryResponse(
                company.getId(), company.getName(), company.getSector(), company.getCity());
    }
}
