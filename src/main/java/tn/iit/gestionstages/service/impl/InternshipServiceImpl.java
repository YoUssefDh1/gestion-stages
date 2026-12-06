package tn.iit.gestionstages.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.CompanyRepository;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.command.InternshipCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class InternshipServiceImpl implements InternshipService {
    private final InternshipRepository internshipRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Internship> findAll() {
        return internshipRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Internship findById(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Internship> findByStudent(Long studentId) {
        return internshipRepository.findByStudentId(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Internship> findBySupervisor(Long teacherId) {
        return internshipRepository.findByStudentSupervisorId(teacherId);
    }

    @Override
    @Transactional(readOnly = true)
    public Internship findSupervisedBy(Long internshipId, Long teacherId) {
        Internship internship = findById(internshipId);
        if (!internship.isSupervisedBy(teacherId)) {
            throw new ResourceNotFoundException("Stage", internshipId);
        }
        return internship;
    }

    @Override
    public Internship create(InternshipCommand command) {
        if (internshipRepository.existsByStudentId(command.studentId())) {
            throw new BusinessRuleException("Cet étudiant possède déjà un stage.");
        }
        validateDates(command);
        Student student = studentRepository.findById(command.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", command.studentId()));
        Company company = companyRepository.findById(command.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", command.companyId()));
        Internship internship = new Internship();
        apply(internship, command);
        internship.setStudent(student);
        internship.setCompany(company);
        student.setInternship(internship);
        return internshipRepository.save(internship);
    }

    @Override
    public Internship update(Long id, InternshipCommand command) {
        Internship internship = findById(id);
        validateDates(command);
        Company company = companyRepository.findById(command.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", command.companyId()));
        apply(internship, command);
        internship.setCompany(company);
        return internshipRepository.save(internship);
    }

    @Override
    public void delete(Long id) {
        Internship internship = findById(id);
        if (internship.getStudent() != null) {
            internship.getStudent().setInternship(null);
        }
        internshipRepository.delete(internship);
    }

    private void validateDates(InternshipCommand command) {
        if (command.endDate().isBefore(command.startDate())) {
            throw new BusinessRuleException("La date de fin ne peut pas précéder la date de début.");
        }
    }

    private void apply(Internship internship, InternshipCommand command) {
        internship.setTitle(command.title());
        internship.setDescription(command.description());
        internship.setStartDate(command.startDate());
        internship.setEndDate(command.endDate());
        internship.setStatus(command.status());
    }
}
