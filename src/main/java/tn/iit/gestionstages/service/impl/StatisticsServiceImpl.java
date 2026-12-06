package tn.iit.gestionstages.service.impl;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.repository.CompanyRepository;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.repository.TeacherRepository;
import tn.iit.gestionstages.service.InternshipStatistics;
import tn.iit.gestionstages.service.StatisticsService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;

    @Override
    public InternshipStatistics compute() {
        Map<InternshipStatus, Long> byStatus = new EnumMap<>(InternshipStatus.class);
        for (InternshipStatus status : InternshipStatus.values()) {
            byStatus.put(status, internshipRepository.countByStatus(status));
        }

        Map<String, Long> byCompany = new LinkedHashMap<>();
        internshipRepository.countByCompanyName().stream()
                .sorted((a, b) -> Long.compare(b.getInternshipCount(), a.getInternshipCount()))
                .forEach(row -> byCompany.put(row.getCompanyName(), row.getInternshipCount()));

        List<tn.iit.gestionstages.domain.Internship> internships = internshipRepository.findAll();
        double average = internships.isEmpty() ? 0.0
                : internships.stream().mapToInt(i -> i.getValidatedProgress()).average().orElse(0.0);

        return new InternshipStatistics(
                studentRepository.count(),
                teacherRepository.count(),
                companyRepository.count(),
                internshipRepository.count(),
                studentRepository.countBySupervisorIsNull(),
                studentRepository.findStudentsWithoutInternship().size(),
                average,
                byStatus,
                byCompany);
    }
}
