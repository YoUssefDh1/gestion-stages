package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Student;

public record SupervisedStudentResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String studentNumber,
        String program,
        InternshipSummaryResponse internship) {

    public static SupervisedStudentResponse from(Student student) {
        return new SupervisedStudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getEmail(),
                student.getStudentNumber(),
                student.getProgram(),
                student.getInternship() == null
                        ? null
                        : InternshipSummaryResponse.from(student.getInternship()));
    }
}
