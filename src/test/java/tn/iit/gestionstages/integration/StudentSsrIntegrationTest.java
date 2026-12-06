package tn.iit.gestionstages.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.Role;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.service.command.StudentCommand;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentSsrIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private StudentService studentService;

    @Test
    void createdStudentRendersOnAdminPage() throws Exception {
        studentService.create(new StudentCommand("Nadia", "Ben Salem", "nadia.integration@iit.tn", "INT-001", "GL3"));
        var principal = new AppUserPrincipal(1L, "admin@iit.tn", "password", Role.ADMIN, null, "Administrateur", true);

        mockMvc.perform(get("/admin/students").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nadia")));
    }
}
