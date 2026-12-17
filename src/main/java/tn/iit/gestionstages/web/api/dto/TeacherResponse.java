package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Teacher;

public record TeacherResponse(
        Long id, String firstName, String lastName, String fullName, String email, String department) {

    public static TeacherResponse from(Teacher teacher) {
        return new TeacherResponse(
                teacher.getId(),
                teacher.getFirstName(),
                teacher.getLastName(),
                teacher.getFullName(),
                teacher.getEmail(),
                teacher.getDepartment());
    }
}
