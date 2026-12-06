package tn.iit.gestionstages.web.ssr;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static tn.iit.gestionstages.web.ssr.SsrTestData.COMPANY_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.INTERNSHIP_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.STUDENT_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.TEACHER_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asAdmin;
import static tn.iit.gestionstages.web.ssr.SsrTestData.fullInternship;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.InternshipStatistics;
import tn.iit.gestionstages.service.command.InternshipCommand;
import tn.iit.gestionstages.service.command.StudentCommand;

class AdminPagesTest extends SsrWebTestSupport {

    private final Internship internship = fullInternship();

    @Test
    void dashboardShowsStatistics() throws Exception {
        Map<InternshipStatus, Long> byStatus = new LinkedHashMap<>();
        byStatus.put(InternshipStatus.IN_PROGRESS, 3L);
        given(statisticsService.compute()).willReturn(new InternshipStatistics(
                12, 4, 5, 3, 2, 9, 37.5, byStatus, Map.of("Sofrecom", 2L)));

        mvc.perform(get("/admin").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Étudiants sans encadrant")))
                .andExpect(content().string(containsString("Sofrecom")))
                .andExpect(content().string(containsString("38%")));
    }

    // ---------- Students ----------

    @Test
    void studentListRendersSupervisorAndInternship() throws Exception {
        given(studentService.findAll()).willReturn(List.of(internship.getStudent()));

        mvc.perform(get("/admin/students").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amira Trabelsi")))
                .andExpect(content().string(containsString("Sami Ben Ali")))
                .andExpect(content().string(containsString("Sofrecom")));
    }

    @Test
    void newStudentFormRenders() throws Exception {
        mvc.perform(get("/admin/students/new").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nouvel étudiant")));
    }

    @Test
    void validStudentIsCreatedThenRedirected() throws Exception {
        mvc.perform(post("/admin/students").with(asAdmin()).with(csrf())
                        .param("firstName", "Amira").param("lastName", "Trabelsi")
                        .param("email", "amira@iit.tn").param("studentNumber", "IIT-1"))
                .andExpect(redirectedUrl("/admin/students"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(studentService).create(new StudentCommand("Amira", "Trabelsi", "amira@iit.tn", "IIT-1", null));
    }

    @Test
    void invalidStudentRedisplaysFormWithErrors() throws Exception {
        mvc.perform(post("/admin/students").with(asAdmin()).with(csrf())
                        .param("firstName", "").param("lastName", "T").param("email", "not-an-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/students/form"))
                .andExpect(model().attributeHasFieldErrors("studentForm", "firstName", "email", "studentNumber"))
                .andExpect(content().string(containsString("Email invalide")));

        verify(studentService, never()).create(any());
    }

    @Test
    void businessRuleErrorIsShownOnTheForm() throws Exception {
        given(studentService.create(any())).willThrow(new BusinessRuleException("Cet email est déjà utilisé."));

        mvc.perform(post("/admin/students").with(asAdmin()).with(csrf())
                        .param("firstName", "A").param("lastName", "B")
                        .param("email", "a@iit.tn").param("studentNumber", "X1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cet email est déjà utilisé.")));
    }

    @Test
    void editStudentFormIsPrefilled() throws Exception {
        given(studentService.findById(STUDENT_ID)).willReturn(internship.getStudent());

        mvc.perform(get("/admin/students/{id}/edit", STUDENT_ID).with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"IIT-2026-001\"")));
    }

    @Test
    void deletingAStudentRefusedByTheServiceShowsAnError() throws Exception {
        willThrow(new BusinessRuleException("Suppression impossible")).given(studentService).delete(STUDENT_ID);

        mvc.perform(post("/admin/students/{id}/delete", STUDENT_ID).with(asAdmin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/students"))
                .andExpect(flash().attribute("errorMessage", "Suppression impossible"));
    }

    @Test
    void assignSupervisorPageListsTeachers() throws Exception {
        given(studentService.findById(STUDENT_ID)).willReturn(internship.getStudent());
        given(teacherService.findAll()).willReturn(List.of(internship.getSupervisor()));

        mvc.perform(get("/admin/students/{id}/supervisor", STUDENT_ID).with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sami Ben Ali — Génie logiciel (1 étudiant(s))")));
    }

    @Test
    void supervisorIsAssigned() throws Exception {
        mvc.perform(post("/admin/students/{id}/supervisor", STUDENT_ID).with(asAdmin()).with(csrf())
                        .param("teacherId", String.valueOf(TEACHER_ID)))
                .andExpect(redirectedUrl("/admin/students"));

        verify(studentService).assignSupervisor(STUDENT_ID, TEACHER_ID);
    }

    @Test
    void unknownStudentShowsNotFoundPage() throws Exception {
        given(studentService.findById(99L)).willThrow(new ResourceNotFoundException("Étudiant", 99L));

        mvc.perform(get("/admin/students/99/edit").with(asAdmin()))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Étudiant introuvable")));
    }

    // ---------- Teachers & companies ----------

    @Test
    void teacherPagesRender() throws Exception {
        given(teacherService.findAll()).willReturn(List.of(internship.getSupervisor()));
        given(teacherService.findById(TEACHER_ID)).willReturn(internship.getSupervisor());

        mvc.perform(get("/admin/teachers").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amira Trabelsi")));
        mvc.perform(get("/admin/teachers/new").with(asAdmin())).andExpect(status().isOk());
        mvc.perform(get("/admin/teachers/{id}/edit", TEACHER_ID).with(asAdmin()))
                .andExpect(content().string(containsString("value=\"G&eacute;nie logiciel\"")));
    }

    @Test
    void companyPagesRender() throws Exception {
        given(companyService.findAll()).willReturn(List.of(internship.getCompany()));
        given(companyService.findById(COMPANY_ID)).willReturn(internship.getCompany());

        mvc.perform(get("/admin/companies").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("rh@sofrecom.tn")));
        mvc.perform(get("/admin/companies/new").with(asAdmin())).andExpect(status().isOk());
        mvc.perform(get("/admin/companies/{id}/edit", COMPANY_ID).with(asAdmin()))
                .andExpect(content().string(containsString("value=\"Sofrecom\"")));
    }

    @Test
    void companyIsUpdated() throws Exception {
        mvc.perform(post("/admin/companies/{id}", COMPANY_ID).with(asAdmin()).with(csrf())
                        .param("name", "Sofrecom Tunisie").param("contactEmail", "rh@sofrecom.tn"))
                .andExpect(redirectedUrl("/admin/companies"));

        verify(companyService).update(eq(COMPANY_ID), any());
    }

    // ---------- Internships ----------

    @Test
    void internshipListAndDetailRender() throws Exception {
        given(internshipService.findAll()).willReturn(List.of(internship));
        given(internshipService.findById(INTERNSHIP_ID)).willReturn(internship);

        mvc.perform(get("/admin/internships").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Plateforme de suivi des stages")))
                .andExpect(content().string(containsString("50%")));

        mvc.perform(get("/admin/internships/{id}", INTERNSHIP_ID).with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Conception UML")))
                .andExpect(content().string(containsString("Documenter les endpoints REST.")))
                .andExpect(content().string(containsString("Modèle JPA terminé.")))
                .andExpect(content().string(containsString("https://github.com/example/stages")));
    }

    @Test
    void internshipFormsRender() throws Exception {
        given(studentService.findWithoutInternship()).willReturn(List.of(internship.getStudent()));
        given(companyService.findAll()).willReturn(List.of(internship.getCompany()));
        given(internshipService.findById(INTERNSHIP_ID)).willReturn(internship);

        mvc.perform(get("/admin/internships/new").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IIT-2026-001")));
        mvc.perform(get("/admin/internships/{id}/edit", INTERNSHIP_ID).with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"2027-02-01\"")));
    }

    @Test
    void internshipWithEndBeforeStartIsRejected() throws Exception {
        mvc.perform(post("/admin/internships").with(asAdmin()).with(csrf())
                        .param("title", "Sujet").param("studentId", "20").param("companyId", "30")
                        .param("status", "PLANNED")
                        .param("startDate", "2027-05-01").param("endDate", "2027-02-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La date de fin doit être postérieure")));

        verify(internshipService, never()).create(any());
    }

    @Test
    void internshipCreationRequiresAStudent() throws Exception {
        mvc.perform(post("/admin/internships").with(asAdmin()).with(csrf())
                        .param("title", "Sujet").param("companyId", "30").param("status", "PLANNED")
                        .param("startDate", "2027-02-01").param("endDate", "2027-05-01"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("internshipForm", "studentId"));
    }

    @Test
    void validInternshipIsCreated() throws Exception {
        mvc.perform(post("/admin/internships").with(asAdmin()).with(csrf())
                        .param("title", "Sujet").param("studentId", "20").param("companyId", "30")
                        .param("status", "PLANNED")
                        .param("startDate", "2027-02-01").param("endDate", "2027-05-31"))
                .andExpect(redirectedUrl("/admin/internships"));

        verify(internshipService).create(new InternshipCommand("Sujet", null,
                java.time.LocalDate.of(2027, 2, 1), java.time.LocalDate.of(2027, 5, 31),
                InternshipStatus.PLANNED, 20L, 30L));
    }
}
