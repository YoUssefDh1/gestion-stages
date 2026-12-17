package tn.iit.gestionstages.web.api.dto;

import java.util.LinkedHashMap;
import java.util.Map;
import tn.iit.gestionstages.service.InternshipStatistics;

public record InternshipStatisticsResponse(
        long totalStudents,
        long totalTeachers,
        long totalCompanies,
        long totalInternships,
        long studentsWithoutSupervisor,
        long studentsWithoutInternship,
        double averageValidatedProgress,
        Map<String, Long> internshipsByStatus,
        Map<String, Long> internshipsByCompany) {

    public static InternshipStatisticsResponse from(InternshipStatistics statistics) {
        Map<String, Long> statuses = new LinkedHashMap<>();
        statistics.internshipsByStatus().forEach(
                (status, count) -> statuses.put(status.name(), count));
        return new InternshipStatisticsResponse(
                statistics.totalStudents(),
                statistics.totalTeachers(),
                statistics.totalCompanies(),
                statistics.totalInternships(),
                statistics.studentsWithoutSupervisor(),
                statistics.studentsWithoutInternship(),
                statistics.averageValidatedProgress(),
                statuses,
                statistics.internshipsByCompany());
    }
}
