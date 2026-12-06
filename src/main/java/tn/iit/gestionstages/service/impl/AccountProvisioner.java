package tn.iit.gestionstages.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.domain.AppUser;
import tn.iit.gestionstages.domain.Role;
import tn.iit.gestionstages.domain.Student;
import tn.iit.gestionstages.domain.Teacher;
import tn.iit.gestionstages.repository.AppUserRepository;

@Component
public class AccountProvisioner {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultPassword;

    public AccountProvisioner(AppUserRepository appUserRepository,
                              PasswordEncoder passwordEncoder,
                              @Value("${app.security.default-password:changeme}") String defaultPassword) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultPassword = defaultPassword;
    }

    public AppUser createStudentAccount(Student student) {
        return createAccount(student.getEmail(), Role.STUDENT, student, null);
    }

    public AppUser createTeacherAccount(Teacher teacher) {
        return createAccount(teacher.getEmail(), Role.TEACHER, null, teacher);
    }

    public void createAdminAccount(String username, String password) {
        if (appUserRepository.existsByUsernameIgnoreCase(username)) {
            return;
        }
        AppUser account = new AppUser();
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole(Role.ADMIN);
        appUserRepository.save(account);
    }

    public void updateUsernameForStudent(Student student) {
        appUserRepository.findByStudentId(student.getId()).ifPresent(account ->
                account.setUsername(student.getEmail()));
    }

    public void updateUsernameForTeacher(Teacher teacher) {
        appUserRepository.findByTeacherId(teacher.getId()).ifPresent(account ->
                account.setUsername(teacher.getEmail()));
    }

    public void deleteStudentAccount(Student student) {
        appUserRepository.findByStudentId(student.getId()).ifPresent(appUserRepository::delete);
    }

    public void deleteTeacherAccount(Teacher teacher) {
        appUserRepository.findByTeacherId(teacher.getId()).ifPresent(appUserRepository::delete);
    }

    private AppUser createAccount(String username, Role role, Student student, Teacher teacher) {
        AppUser account = new AppUser();
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(defaultPassword));
        account.setRole(role);
        account.setStudent(student);
        account.setTeacher(teacher);
        return appUserRepository.save(account);
    }
}
