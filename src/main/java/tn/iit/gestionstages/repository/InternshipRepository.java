package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;

public interface InternshipRepository extends JpaRepository<Internship, Long> {
    Optional<Internship> findByStudentId(Long studentId);
    List<Internship> findByStudentSupervisorId(Long supervisorId);
    boolean existsByStudentId(Long studentId);
    boolean existsByCompanyId(Long companyId);
    long countByStatus(InternshipStatus status);

    @Query("select i.company.name as companyName, count(i) as internshipCount "
            + "from Internship i group by i.company.name")
    List<CompanyInternshipCount> countByCompanyName();

    interface CompanyInternshipCount {
        String getCompanyName();
        Long getInternshipCount();
    }
}
