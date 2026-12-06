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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tn.iit.gestionstages.web.ssr.SsrTestData.INTERNSHIP_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.STUDENT_ID;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asStudent;
import static tn.iit.gestionstages.web.ssr.SsrTestData.fullInternship;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.service.command.DeliverableCommand;
import tn.iit.gestionstages.service.command.ProgressReportCommand;

class StudentPagesTest extends SsrWebTestSupport {

    private void withInternship() {
        given(internshipService.findByStudent(STUDENT_ID)).willReturn(Optional.of(fullInternship()));
    }

    private void withoutInternship() {
        given(internshipService.findByStudent(STUDENT_ID)).willReturn(Optional.empty());
    }

    @Test
    void overviewShowsInternshipAndSupervisorFeedback() throws Exception {
        withInternship();

        mvc.perform(get("/student").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Plateforme de suivi des stages")))
                .andExpect(content().string(containsString("Sami Ben Ali")))
                .andExpect(content().string(containsString("Documenter les endpoints REST.")))
                .andExpect(content().string(containsString("Salle B12")));
    }

    @Test
    void overviewWithoutInternshipShowsAMessage() throws Exception {
        withoutInternship();

        mvc.perform(get("/student").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucun stage ne vous est encore affecté")));
    }

    @Test
    void progressPagesNeedAnInternship() throws Exception {
        withoutInternship();

        mvc.perform(get("/student/progress").with(asStudent()))
                .andExpect(redirectedUrl("/student"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    void progressIsDeclared() throws Exception {
        withInternship();

        mvc.perform(get("/student/progress").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Modèle JPA terminé.")));

        mvc.perform(post("/student/progress").with(asStudent()).with(csrf())
                        .param("declaredProgress", "60").param("content", "API REST terminée"))
                .andExpect(redirectedUrl("/student/progress"));

        verify(progressReportService).declare(INTERNSHIP_ID, new ProgressReportCommand("API REST terminée", 60));
    }

    @Test
    void progressAbove100IsRejected() throws Exception {
        withInternship();

        mvc.perform(post("/student/progress").with(asStudent()).with(csrf())
                        .param("declaredProgress", "150").param("content", "x"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("progressForm", "declaredProgress"));

        verify(progressReportService, never()).declare(anyLong(), any());
    }

    @Test
    void deliverableIsSubmitted() throws Exception {
        withInternship();

        mvc.perform(get("/student/deliverables").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("https://github.com/example/stages")));

        mvc.perform(post("/student/deliverables").with(asStudent()).with(csrf())
                        .param("title", "Rapport").param("url", "https://drive.example/rapport.pdf"))
                .andExpect(redirectedUrl("/student/deliverables"));

        verify(deliverableService).submit(INTERNSHIP_ID,
                new DeliverableCommand("Rapport", "https://drive.example/rapport.pdf", null));
    }

    @Test
    void deliverableLinkMustBeHttp() throws Exception {
        withInternship();

        mvc.perform(post("/student/deliverables").with(asStudent()).with(csrf())
                        .param("title", "Rapport").param("url", "javascript:alert(1)"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("deliverableForm", "url"));

        verify(deliverableService, never()).submit(anyLong(), any());
    }
}
