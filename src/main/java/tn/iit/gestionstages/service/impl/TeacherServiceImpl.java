package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.repository.TeacherRepository;
import tn.iit.gestionstages.repository.AppUserRepository;
import tn.iit.gestionstages.service.TeacherService;
import tn.iit.gestionstages.service.command.TeacherCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherServiceImpl implements TeacherService {
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final AccountProvisioner accountProvisioner;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> findAll() {
        return teacherRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Teacher findById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    public Teacher create(TeacherCommand command) {
        validateEmailUnique(command.email(), null);
        if (appUserRepository.existsByUsernameIgnoreCase(command.email())) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée comme identifiant.");
        }
        Teacher teacher = new Teacher();
        apply(teacher, command);
        teacher = teacherRepository.save(teacher);
        accountProvisioner.createTeacherAccount(teacher);
        return teacher;
    }

    @Override
    public Teacher update(Long id, TeacherCommand command) {
        Teacher teacher = findById(id);
        validateEmailUnique(command.email(), id);
        apply(teacher, command);
        teacher = teacherRepository.save(teacher);
        accountProvisioner.updateUsernameForTeacher(teacher);
        return teacher;
    }

    @Override
    public void delete(Long id) {
        Teacher teacher = findById(id);
        if (!studentRepository.findBySupervisorIdOrderByLastNameAsc(id).isEmpty()) {
            throw new BusinessRuleException("Cet enseignant encadre encore des étudiants.");
        }
        accountProvisioner.deleteTeacherAccount(teacher);
        teacherRepository.delete(teacher);
    }

    private void validateEmailUnique(String email, Long id) {
        boolean taken = id == null
                ? teacherRepository.existsByEmailIgnoreCase(email)
                : teacherRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (taken) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée.");
        }
    }

    private void apply(Teacher teacher, TeacherCommand command) {
        teacher.setFirstName(command.firstName());
        teacher.setLastName(command.lastName());
        teacher.setEmail(command.email());
        teacher.setDepartment(command.department());
    }
}
