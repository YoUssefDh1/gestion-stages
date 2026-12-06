package tn.iit.gestionstages.web.ssr;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.domain.Deliverable;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.domain.Meeting;
import tn.iit.gestionstages.domain.Milestone;
import tn.iit.gestionstages.domain.Observation;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.domain.ProgressReport;
import tn.iit.gestionstages.domain.Role;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.security.AppUserPrincipal;

/** In-memory object graph used to render the Thymeleaf pages in web-layer tests. */
public final class SsrTestData {

    public static final long TEACHER_ID = 10L;
    public static final long STUDENT_ID = 20L;
    public static final long COMPANY_ID = 30L;
    public static final long INTERNSHIP_ID = 40L;

    private SsrTestData() {
    }

    public static RequestPostProcessor asAdmin() {
        return user(new AppUserPrincipal(1L, "admin@iit.tn", "x", Role.ADMIN, null, "Administrateur", true));
    }

    public static RequestPostProcessor asTeacher() {
        return user(new AppUserPrincipal(2L, "prof@iit.tn", "x", Role.TEACHER, TEACHER_ID, "Sami Ben Ali", true));
    }

    public static RequestPostProcessor asStudent() {
        return user(new AppUserPrincipal(3L, "amira@iit.tn", "x", Role.STUDENT, STUDENT_ID, "Amira Trabelsi", true));
    }

    public static Teacher teacher() {
        Teacher teacher = new Teacher();
        teacher.setId(TEACHER_ID);
        teacher.setFirstName("Sami");
        teacher.setLastName("Ben Ali");
        teacher.setEmail("prof@iit.tn");
        teacher.setDepartment("Génie logiciel");
        return teacher;
    }

    public static Student student() {
        Student student = new Student();
        student.setId(STUDENT_ID);
        student.setFirstName("Amira");
        student.setLastName("Trabelsi");
        student.setEmail("amira@iit.tn");
        student.setStudentNumber("IIT-2026-001");
        student.setProgram("GL3");
        return student;
    }

    public static Company company() {
        Company company = new Company();
        company.setId(COMPANY_ID);
        company.setName("Sofrecom");
        company.setSector("Télécom");
        company.setCity("Sfax");
        company.setContactName("Mme Karray");
        company.setContactEmail("rh@sofrecom.tn");
        return company;
    }

    /** A complete internship: student supervised by {@link #teacher()}, with every kind of follow-up item. */
    public static Internship fullInternship() {
        Teacher teacher = teacher();
        Student student = student();
        Company company = company();
        student.setSupervisor(teacher);
        teacher.getStudents().add(student);

        Internship internship = new Internship();
        internship.setId(INTERNSHIP_ID);
        internship.setTitle("Plateforme de suivi des stages");
        internship.setDescription("Application Spring Boot SSR + CSR");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStatus(InternshipStatus.IN_PROGRESS);
        internship.setStudent(student);
        internship.setCompany(company);
        student.setInternship(internship);
        company.getInternships().add(internship);

        Milestone done = milestone(1L, "Analyse des besoins", internship);
        done.validate("Très bien");
        Milestone pending = milestone(2L, "Conception UML", internship);
        internship.getMilestones().addAll(java.util.List.of(done, pending));

        Meeting planned = new Meeting();
        planned.setId(1L);
        planned.setScheduledAt(LocalDateTime.of(2027, 3, 1, 10, 0));
        planned.setLocation("Salle B12");
        planned.setAgenda("Point d'étape");
        planned.setInternship(internship);
        internship.getMeetings().add(planned);

        Observation observation = new Observation();
        observation.setId(1L);
        observation.setType(ObservationType.RECOMMENDATION);
        observation.setContent("Documenter les endpoints REST.");
        observation.setCreatedAt(LocalDateTime.of(2027, 3, 2, 9, 0));
        observation.setInternship(internship);
        internship.getObservations().add(observation);

        ProgressReport report = new ProgressReport();
        report.setId(1L);
        report.setContent("Modèle JPA terminé.");
        report.setDeclaredProgress(40);
        report.setCreatedAt(LocalDateTime.of(2027, 3, 3, 18, 0));
        report.setInternship(internship);
        internship.getProgressReports().add(report);

        Deliverable deliverable = new Deliverable();
        deliverable.setId(1L);
        deliverable.setTitle("Dépôt Git");
        deliverable.setUrl("https://github.com/example/stages");
        deliverable.setSubmittedAt(LocalDateTime.of(2027, 3, 4, 12, 0));
        deliverable.setInternship(internship);
        internship.getDeliverables().add(deliverable);

        return internship;
    }

    private static Milestone milestone(Long id, String title, Internship internship) {
        Milestone milestone = new Milestone();
        milestone.setId(id);
        milestone.setTitle(title);
        milestone.setDueDate(LocalDate.of(2027, 3, 15));
        milestone.setInternship(internship);
        return milestone;
    }
}
