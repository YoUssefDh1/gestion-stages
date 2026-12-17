package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Student;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String studentNumber,
        String program,
        PersonSummary supervisor,
        Long internshipId) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getEmail(),
                student.getStudentNumber(),
                student.getProgram(),
                PersonSummary.from(student.getSupervisor()),
                student.getInternship() == null ? null : student.getInternship().getId());
    }
}
