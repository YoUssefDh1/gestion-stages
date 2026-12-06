package tn.iit.gestionstages.service;

import java.util.Map;
import tn.iit.gestionstages.domain.InternshipStatus;

/**
 * Read model for the admin dashboard.
 *
 * @param internshipsByStatus      every status is present, with 0 when there is none
 * @param internshipsByCompany     company name → number of internships, sorted by count descending
 * @param averageValidatedProgress average of {@code Internship#getValidatedProgress()}, 0 when no internship
 */
public record InternshipStatistics(
        long totalStudents,
        long totalTeachers,
        long totalCompanies,
        long totalInternships,
        long studentsWithoutSupervisor,
        long studentsWithoutInternship,
        double averageValidatedProgress,
        Map<InternshipStatus, Long> internshipsByStatus,
        Map<String, Long> internshipsByCompany) {
}
