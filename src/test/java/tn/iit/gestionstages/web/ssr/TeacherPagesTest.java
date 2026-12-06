package tn.iit.gestionstages.web.ssr;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tn.iit.gestionstages.web.ssr.SsrTestData.INTERNSHIP_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.TEACHER_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asTeacher;
import static tn.iit.gestionstages.web.ssr.SsrTestData.fullInternship;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.command.MeetingCommand;
import tn.iit.gestionstages.service.command.ObservationCommand;

class TeacherPagesTest extends SsrWebTestSupport {

    private static final String FOLLOW_UP = "/teacher/internships/" + INTERNSHIP_ID;

    private final Internship internship = fullInternship();

    @BeforeEach
    void supervisedInternship() {
        given(internshipService.findSupervisedBy(INTERNSHIP_ID, TEACHER_ID)).willReturn(internship);
    }

    @Test
    void dashboardListsAssignedStudents() throws Exception {
        given(studentService.findBySupervisor(TEACHER_ID)).willReturn(List.of(internship.getStudent()));

        mvc.perform(get("/teacher").with(asTeacher()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amira Trabelsi")))
                .andExpect(content().string(containsString("IIT-2026-001 · GL3")))
                .andExpect(content().string(containsString(FOLLOW_UP)));
    }

    @Test
    void followUpPageShowsEverySection() throws Exception {
        mvc.perform(get(FOLLOW_UP).with(asTeacher()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Suivi de Amira Trabelsi")))
                .andExpect(content().string(containsString("Valider l'étape")))
                .andExpect(content().string(containsString("Marquer comme effectuée")))
                .andExpect(content().string(containsString("Documenter les endpoints REST.")))
                .andExpect(content().string(containsString("Modèle JPA terminé.")));
    }

    @Test
    void internshipOfAnotherTeachersStudentIsNotFound() throws Exception {
        given(internshipService.findSupervisedBy(77L, TEACHER_ID))
                .willThrow(new ResourceNotFoundException("Stage", 77L));

        mvc.perform(get("/teacher/internships/77").with(asTeacher()))
                .andExpect(status().isNotFound());
        mvc.perform(post("/teacher/internships/77/observations").with(asTeacher()).with(csrf())
                        .param("type", "OBSERVATION").param("content", "x"))
                .andExpect(status().isNotFound());

        verify(observationService, never()).add(anyLong(), any());
    }

    @Test
    void milestoneIsAddedAndValidated() throws Exception {
        mvc.perform(post(FOLLOW_UP + "/milestones").with(asTeacher()).with(csrf())
                        .param("title", "Tests").param("dueDate", "2027-04-01"))
                .andExpect(redirectedUrl(FOLLOW_UP))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(post(FOLLOW_UP + "/milestones/2/validate").with(asTeacher()).with(csrf())
                        .param("feedback", "Bon travail"))
                .andExpect(redirectedUrl(FOLLOW_UP));

        verify(milestoneService).create(any(), any());
        verify(milestoneService).validate(INTERNSHIP_ID, 2L, "Bon travail");
    }

    @Test
    void milestoneWithoutTitleIsRefusedWithAMessage() throws Exception {
        mvc.perform(post(FOLLOW_UP + "/milestones").with(asTeacher()).with(csrf()).param("title", ""))
                .andExpect(redirectedUrl(FOLLOW_UP))
                .andExpect(flash().attribute("errorMessage", "Le titre de l'étape est obligatoire"));

        verify(milestoneService, never()).create(any(), any());
    }

    @Test
    void meetingIsScheduledFromDatetimeLocalInput() throws Exception {
        mvc.perform(post(FOLLOW_UP + "/meetings").with(asTeacher()).with(csrf())
                        .param("scheduledAt", "2027-03-10T14:30").param("location", "Teams"))
                .andExpect(redirectedUrl(FOLLOW_UP));

        verify(meetingService).schedule(INTERNSHIP_ID,
                new MeetingCommand(LocalDateTime.of(2027, 3, 10, 14, 30), "Teams", null));
    }

    @Test
    void refusedActionGoesBackToThePageWithTheReason() throws Exception {
        given(meetingService.cancel(INTERNSHIP_ID, 1L))
                .willThrow(new BusinessRuleException("Seule une réunion planifiée peut être modifiée."));

        mvc.perform(post(FOLLOW_UP + "/meetings/1/cancel").with(asTeacher()).with(csrf())
                        .header("Referer", "http://localhost:8080" + FOLLOW_UP))
                .andExpect(redirectedUrl(FOLLOW_UP))
                .andExpect(flash().attribute("errorMessage", "Seule une réunion planifiée peut être modifiée."));
    }

    @Test
    void refusedActionNeverRedirectsToAnotherSite() throws Exception {
        given(meetingService.cancel(INTERNSHIP_ID, 1L)).willThrow(new BusinessRuleException("Refusé"));

        mvc.perform(post(FOLLOW_UP + "/meetings/1/cancel").with(asTeacher()).with(csrf())
                        .header("Referer", "https://evil.example//phishing"))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Refusé")));
    }

    @Test
    void meetingMinutesAreRecorded() throws Exception {
        mvc.perform(post(FOLLOW_UP + "/meetings/1/complete").with(asTeacher()).with(csrf())
                        .param("summary", "  Bon avancement  "))
                .andExpect(redirectedUrl(FOLLOW_UP));

        verify(meetingService).complete(INTERNSHIP_ID, 1L, "Bon avancement");
    }

    @Test
    void recommendationIsAdded() throws Exception {
        mvc.perform(post(FOLLOW_UP + "/observations").with(asTeacher()).with(csrf())
                        .param("type", "RECOMMENDATION").param("content", "Ajouter des tests"))
                .andExpect(redirectedUrl(FOLLOW_UP))
                .andExpect(flash().attribute("successMessage", "Recommandation ajoutée."));

        verify(observationService).add(INTERNSHIP_ID,
                new ObservationCommand(ObservationType.RECOMMENDATION, "Ajouter des tests"));
    }
}
