package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.AppUserRepository;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.repository.TeacherRepository;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.service.command.StudentCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final InternshipRepository internshipRepository;
    private final AppUserRepository appUserRepository;
    private final AccountProvisioner accountProvisioner;

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAll() {
        return studentRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findBySupervisor(Long teacherId) {
        return studentRepository.findBySupervisorIdOrderByLastNameAsc(teacherId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findWithoutInternship() {
        return studentRepository.findStudentsWithoutInternship();
    }

    @Override
    public Student create(StudentCommand command) {
        validateEmailUnique(command.email(), null);
        if (appUserRepository.existsByUsernameIgnoreCase(command.email())) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée comme identifiant.");
        }
        if (studentRepository.existsByStudentNumber(command.studentNumber())) {
            throw new BusinessRuleException("Ce numéro étudiant est déjà utilisé.");
        }
        Student student = new Student();
        apply(student, command);
        student = studentRepository.save(student);
        accountProvisioner.createStudentAccount(student);
        return student;
    }

    @Override
    public Student update(Long id, StudentCommand command) {
        Student student = findById(id);
        validateEmailUnique(command.email(), id);
        if (studentRepository.existsByStudentNumberAndIdNot(command.studentNumber(), id)) {
            throw new BusinessRuleException("Ce numéro étudiant est déjà utilisé.");
        }
        apply(student, command);
        student = studentRepository.save(student);
        accountProvisioner.updateUsernameForStudent(student);
        return student;
    }

    @Override
    public void delete(Long id) {
        Student student = findById(id);
        internshipRepository.findByStudentId(id).ifPresent(internshipRepository::delete);
        accountProvisioner.deleteStudentAccount(student);
        studentRepository.delete(student);
    }

    @Override
    public Student assignSupervisor(Long studentId, Long teacherId) {
        Student student = findById(studentId);
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", teacherId));
        student.setSupervisor(teacher);
        return studentRepository.save(student);
    }

    @Override
    public Student removeSupervisor(Long studentId) {
        Student student = findById(studentId);
        student.setSupervisor(null);
        return studentRepository.save(student);
    }

    private void validateEmailUnique(String email, Long id) {
        boolean taken = id == null
                ? studentRepository.existsByEmailIgnoreCase(email)
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (taken) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée.");
        }
    }

    private void apply(Student student, StudentCommand command) {
        student.setFirstName(command.firstName());
        student.setLastName(command.lastName());
        student.setEmail(command.email());
        student.setStudentNumber(command.studentNumber());
        student.setProgram(command.program());
    }
}
