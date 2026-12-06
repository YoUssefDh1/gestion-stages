package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.domain.Deliverable;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.domain.Milestone;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.domain.Teacher;

@DataJpaTest
class PersistenceRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private InternshipRepository internshipRepository;
    @Autowired
    private MilestoneRepository milestoneRepository;
    @Autowired
    private DeliverableRepository deliverableRepository;

    @Test
    void findsStudentsWithoutInternship() {
        Student withInternship = student("Ines", "Ina", "ines@iit.tn", "G1");
        Student withoutInternship = student("Omar", "Ali", "omar@iit.tn", "G2");
        withInternship = studentRepository.save(withInternship);
        withoutInternship = studentRepository.save(withoutInternship);

        Company company = companyRepository.save(company("Sofrecom"));
        Internship internship = internship(withInternship, company);
        internshipRepository.save(internship);

        assertThat(studentRepository.findStudentsWithoutInternship())
                .extracting(Student::getId)
                .contains(withoutInternship.getId())
                .doesNotContain(withInternship.getId());
    }

    @Test
    void findsChildOnlyForOwningInternship() {
        Student student = studentRepository.save(student("Amira", "Trabelsi", "amira@iit.tn", "S1"));
        Company company = companyRepository.save(company("Vermeg"));
        Internship internship = internshipRepository.save(internship(student, company));
        Milestone milestone = new Milestone();
        milestone.setTitle("Analyse");
        milestone.setDueDate(LocalDate.now());
        milestone.setInternship(internship);
        milestone = milestoneRepository.save(milestone);

        assertThat(milestoneRepository.findByIdAndInternshipId(milestone.getId(), internship.getId())).isPresent();
        assertThat(milestoneRepository.findByIdAndInternshipId(milestone.getId(), internship.getId() + 100)).isEmpty();
    }

    @Test
    void deletingInternshipDeletesCascadeChildren() {
        Student student = studentRepository.save(student("Youssef", "Dhahri", "youssef@iit.tn", "S2"));
        Company company = companyRepository.save(company("Telnet"));
        Internship internship = internshipRepository.save(internship(student, company));
        student.setInternship(internship);
        studentRepository.save(student);

        Milestone milestone = new Milestone();
        milestone.setTitle("Conception");
        milestone.setInternship(internship);
        internship.getMilestones().add(milestone);
        milestoneRepository.save(milestone);
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle("Depot");
        deliverable.setUrl("https://example.com");
        deliverable.setInternship(internship);
        internship.getDeliverables().add(deliverable);
        deliverableRepository.save(deliverable);

        entityManager.flush();
        entityManager.clear();
        Internship managedInternship = entityManager.find(Internship.class, internship.getId());
        entityManager.remove(managedInternship);
        entityManager.flush();

        assertThat(internshipRepository.findById(internship.getId())).isEmpty();
        assertThat(milestoneRepository.count()).isZero();
        assertThat(deliverableRepository.count()).isZero();
    }

    private Student student(String firstName, String lastName, String email, String number) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setStudentNumber(number);
        student.setProgram("GL3");
        return student;
    }

    private Teacher teacher(String email) {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Ben Ali");
        teacher.setEmail(email);
        return teacherRepository.save(teacher);
    }

    private Company company(String name) {
        Company company = new Company();
        company.setName(name);
        return company;
    }

    private Internship internship(Student student, Company company) {
        Internship internship = new Internship();
        internship.setTitle("Stage");
        internship.setStartDate(LocalDate.now());
        internship.setEndDate(LocalDate.now().plusMonths(3));
        internship.setStatus(InternshipStatus.PLANNED);
        internship.setStudent(student);
        internship.setCompany(company);
        return internship;
    }
}
