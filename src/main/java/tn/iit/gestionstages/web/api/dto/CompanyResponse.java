package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Company;

public record CompanyResponse(
        Long id,
        String name,
        String sector,
        String address,
        String city,
        String contactName,
        String contactEmail,
        String contactPhone) {

    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getSector(),
                company.getAddress(),
                company.getCity(),
                company.getContactName(),
                company.getContactEmail(),
                company.getContactPhone());
    }
}
