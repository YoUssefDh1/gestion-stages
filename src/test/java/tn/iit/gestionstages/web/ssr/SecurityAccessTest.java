package tn.iit.gestionstages.web.ssr;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asAdmin;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asStudent;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asTeacher;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

class SecurityAccessTest extends SsrWebTestSupport {

    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Se connecter")))
                .andExpect(content().string(Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void jwtLoginDoesNotRequireASeparateCsrfToken() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/admin/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void anonymousApiCallGets401InsteadOfRedirect() throws Exception {
        mvc.perform(get("/api/admin/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin").with(asStudent()))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherCannotOpenStudentPages() throws Exception {
        mvc.perform(get("/student").with(asTeacher()))
                .andExpect(status().isForbidden());
    }

    @Test
    void formPostWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/admin/companies").with(asAdmin()).param("name", "ACME"))
                .andExpect(status().isForbidden());
    }

    @Test
    void homeRedirectsEachRoleToItsSpace() throws Exception {
        mvc.perform(get("/").with(asAdmin())).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/").with(asTeacher())).andExpect(redirectedUrl("/teacher"));
        mvc.perform(get("/").with(asStudent())).andExpect(redirectedUrl("/student"));
    }

    @Test
    void logoutRedirectsToLoginPage() throws Exception {
        mvc.perform(post("/logout").with(asAdmin()).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));
    }
}
