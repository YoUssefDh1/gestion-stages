package tn.iit.gestionstages.web.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tn.iit.gestionstages.web.ssr.SsrTestData.INTERNSHIP_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.STUDENT_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.TEACHER_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asAdmin;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asStudent;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asTeacher;
import static tn.iit.gestionstages.web.ssr.SsrTestData.fullInternship;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.command.StudentCommand;

class ApiControllersTest extends ApiWebTestSupport {

    private static final String STUDENT_JSON = """
            {"firstName":"Amira","lastName":"Trabelsi","email":"amira@iit.tn",
             "studentNumber":"IIT-2026-001","program":"GL3"}
            """;

    @Test
    void adminStudentListAndDetail() throws Exception {
        var internship = fullInternship();
        given(studentService.findAll()).willReturn(List.of(internship.getStudent()));
        given(studentService.findById(STUDENT_ID)).willReturn(internship.getStudent());

        mvc.perform(get("/api/admin/students").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Amira Trabelsi"))
                .andExpect(jsonPath("$[0].supervisor.fullName").value("Sami Ben Ali"))
                .andExpect(jsonPath("$[0].internshipId").value(INTERNSHIP_ID));

        mvc.perform(get("/api/admin/students/{id}", STUDENT_ID).with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("amira@iit.tn"));
    }

    @Test
    void adminStudentCreateUpdateAndDelete() throws Exception {
        var student = fullInternship().getStudent();
        given(studentService.create(any(StudentCommand.class))).willReturn(student);
        given(studentService.update(any(Long.class), any(StudentCommand.class))).willReturn(student);

        mvc.perform(post("/api/admin/students").with(asAdmin()).with(csrf())
                        .contentType(APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/admin/students/" + STUDENT_ID))
                .andExpect(jsonPath("$.id").value(STUDENT_ID));

        mvc.perform(put("/api/admin/students/{id}", STUDENT_ID).with(asAdmin()).with(csrf())
                        .contentType(APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Amira Trabelsi"));

        mvc.perform(delete("/api/admin/students/{id}", STUDENT_ID).with(asAdmin()).with(csrf()))
                .andExpect(status().isNoContent());
        verify(studentService).delete(STUDENT_ID);
    }

    @Test
    void validationErrorsReturnProblemDetailErrors() throws Exception {
        mvc.perform(post("/api/admin/students").with(asAdmin()).with(csrf())
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"Trabelsi","email":"bad",
                                 "studentNumber":"","program":"GL3"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La requête contient des erreurs."))
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").value("Email invalide"));
    }

    @Test
    void businessErrorReturnsConflict() throws Exception {
        given(studentService.create(any(StudentCommand.class)))
                .willThrow(new BusinessRuleException("Cette adresse e-mail est déjà utilisée."));

        mvc.perform(post("/api/admin/students").with(asAdmin()).with(csrf())
                        .contentType(APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cette adresse e-mail est déjà utilisée."));
    }

    @Test
    void notFoundReturnsProblemDetail() throws Exception {
        given(studentService.findById(99L))
                .willThrow(new ResourceNotFoundException("Étudiant", 99L));

        mvc.perform(get("/api/admin/students/{id}", 99L).with(asAdmin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Étudiant introuvable (id = 99)"));
    }

    @Test
    void teacherCannotAccessNonSupervisedInternship() throws Exception {
        given(internshipService.findSupervisedBy(INTERNSHIP_ID, TEACHER_ID))
                .willThrow(new ResourceNotFoundException("Stage", INTERNSHIP_ID));

        mvc.perform(get("/api/teacher/internships/{id}", INTERNSHIP_ID).with(asTeacher()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void studentEndpointsResolveOwnInternship() throws Exception {
        var internship = fullInternship();
        given(internshipService.findByStudent(STUDENT_ID)).willReturn(Optional.of(internship));
        given(progressReportService.findByInternship(INTERNSHIP_ID))
                .willReturn(internship.getProgressReports());

        mvc.perform(get("/api/student/internship").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.fullName").value("Amira Trabelsi"))
                .andExpect(jsonPath("$.milestones").isArray());

        mvc.perform(get("/api/student/progress-reports").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].declaredProgress").value(40));
    }

    @Test
    void authMeReturnsCsrfToken() throws Exception {
        mvc.perform(get("/api/auth/me").with(asAdmin()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin@iit.tn"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.csrfHeaderName").value("X-CSRF-TOKEN"))
                .andExpect(jsonPath("$.csrfToken").isNotEmpty());
    }

    @Test
    void postWithoutCsrfIsForbidden() throws Exception {
        mvc.perform(post("/api/admin/students").with(asAdmin())
                        .contentType(APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousApiCallIsUnauthorized() throws Exception {
        mvc.perform(get("/api/admin/students"))
                .andExpect(status().isUnauthorized());
    }
}
