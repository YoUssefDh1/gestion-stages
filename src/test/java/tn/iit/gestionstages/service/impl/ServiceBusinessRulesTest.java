package tn.iit.gestionstages.service.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.domain.Deliverable;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AppUserRepository;
import tn.iit.gestionstages.repository.CompanyRepository;
import tn.iit.gestionstages.repository.DeliverableRepository;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.MilestoneRepository;
import tn.iit.gestionstages.repository.ProgressReportRepository;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.repository.TeacherRepository;
import tn.iit.gestionstages.service.command.DeliverableCommand;
import tn.iit.gestionstages.service.command.InternshipCommand;
import tn.iit.gestionstages.service.command.ProgressReportCommand;
import tn.iit.gestionstages.service.command.StudentCommand;
import tn.iit.gestionstages.service.command.TeacherCommand;

@ExtendWith(MockitoExtension.class)
class ServiceBusinessRulesTest {
    @Mock private StudentRepository studentRepository;
    @Mock private TeacherRepository teacherRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private InternshipRepository internshipRepository;
    @Mock private AppUserRepository appUserRepository;
    @Mock private AccountProvisioner accountProvisioner;
    @Mock private ProgressReportRepository progressReportRepository;
    @Mock private DeliverableRepository deliverableRepository;
    @Mock private MilestoneRepository milestoneRepository;

    @InjectMocks private StudentServiceImpl studentService;
    @InjectMocks private TeacherServiceImpl teacherService;
    @InjectMocks private CompanyServiceImpl companyService;
    @InjectMocks private InternshipServiceImpl internshipService;
    @InjectMocks private ProgressReportServiceImpl progressReportService;
    @InjectMocks private DeliverableServiceImpl deliverableService;

    @Test
    void studentRejectsDuplicateEmail() {
        when(studentRepository.existsByEmailIgnoreCase("a@iit.tn")).thenReturn(true);
        assertThatThrownBy(() -> studentService.create(new StudentCommand("A", "B", "a@iit.tn", "N1", "GL3")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void studentRejectsDuplicateStudentNumber() {
        when(studentRepository.existsByStudentNumber("N1")).thenReturn(true);
        assertThatThrownBy(() -> studentService.create(new StudentCommand("A", "B", "a@iit.tn", "N1", "GL3")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void studentRejectsEmailUsedAsAccount() {
        when(appUserRepository.existsByUsernameIgnoreCase("a@iit.tn")).thenReturn(true);
        assertThatThrownBy(() -> studentService.create(new StudentCommand("A", "B", "a@iit.tn", "N1", "GL3")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void studentCreateHappyPath() {
        Student student = new Student();
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student value = invocation.getArgument(0);
            value.setId(10L);
            return value;
        });
        studentService.create(new StudentCommand("A", "B", "a@iit.tn", "N1", "GL3"));
        verify(accountProvisioner).createStudentAccount(any(Student.class));
    }

    @Test
    void teacherRejectsSupervisedStudentsOnDelete() {
        Teacher teacher = new Teacher();
        teacher.setId(3L);
        when(teacherRepository.findById(3L)).thenReturn(Optional.of(teacher));
        when(studentRepository.findBySupervisorIdOrderByLastNameAsc(3L))
                .thenReturn(java.util.List.of(new Student()));
        assertThatThrownBy(() -> teacherService.delete(3L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void teacherRejectsDuplicateEmail() {
        when(teacherRepository.existsByEmailIgnoreCase("t@iit.tn")).thenReturn(true);
        assertThatThrownBy(() -> teacherService.create(new TeacherCommand("T", "T", "t@iit.tn", "GL")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void companyRejectsDeletionWithInternship() {
        Company company = new Company();
        company.setId(4L);
        when(companyRepository.findById(4L)).thenReturn(Optional.of(company));
        when(internshipRepository.existsByCompanyId(4L)).thenReturn(true);
        assertThatThrownBy(() -> companyService.delete(4L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void companyRejectsDuplicateName() {
        when(companyRepository.existsByNameIgnoreCase("Sofrecom")).thenReturn(true);
        assertThatThrownBy(() -> companyService.create(new tn.iit.gestionstages.service.command.CompanyCommand(
                "Sofrecom", null, null, null, null, null, null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void internshipRejectsDuplicateStudent() {
        when(internshipRepository.existsByStudentId(1L)).thenReturn(true);
        var command = new InternshipCommand("Stage", null, LocalDate.now(), LocalDate.now().plusDays(1),
                InternshipStatus.PLANNED, 1L, 2L);
        assertThatThrownBy(() -> internshipService.create(command)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void internshipRejectsInvalidDates() {
        var command = new InternshipCommand("Stage", null, LocalDate.now(), LocalDate.now().minusDays(1),
                InternshipStatus.PLANNED, 1L, 2L);
        assertThatThrownBy(() -> internshipService.create(command)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void internshipFindSupervisedByRejectsWrongSupervisor() {
        Student student = new Student();
        student.setSupervisor(null);
        Internship internship = new Internship();
        internship.setId(8L);
        internship.setStudent(student);
        when(internshipRepository.findById(8L)).thenReturn(Optional.of(internship));
        assertThatThrownBy(() -> internshipService.findSupervisedBy(8L, 3L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void progressReportRejectsOutOfRangeValue() {
        assertThatThrownBy(() -> progressReportService.declare(1L, new ProgressReportCommand("x", 101)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void deliverableRejectsNonHttpUrl() {
        assertThatThrownBy(() -> deliverableService.submit(1L,
                new DeliverableCommand("Depot", "ftp://example.com", "x")))
                .isInstanceOf(BusinessRuleException.class);
    }
}
