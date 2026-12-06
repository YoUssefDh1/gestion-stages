package tn.iit.gestionstages.service.command;

public record CompanyCommand(String name, String sector, String address, String city,
                             String contactName, String contactEmail, String contactPhone) {
}
