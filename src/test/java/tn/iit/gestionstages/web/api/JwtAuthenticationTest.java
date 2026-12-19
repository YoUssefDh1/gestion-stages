package tn.iit.gestionstages.web.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.Role;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.security.JwtAuthenticationFilter;
import tn.iit.gestionstages.security.JwtTokenService;
import tn.iit.gestionstages.security.SecurityConfig;
import tn.iit.gestionstages.service.StatisticsService;
import tn.iit.gestionstages.web.api.admin.AdminStatisticsController;
import tn.iit.gestionstages.web.api.common.AuthController;

/**
 * Tokens issued by the real {@link JwtTokenService} must authenticate API calls on their own,
 * without any session, whether sent as a bearer header or as the {@code ACCESS_TOKEN} cookie.
 */
@WebMvcTest(controllers = {AuthController.class, AdminStatisticsController.class})
@Import({SecurityConfig.class, JwtTokenService.class, JwtAuthenticationFilter.class})
class JwtAuthenticationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @MockitoBean
    private StatisticsService statisticsService;

    private String tokenFor(Role role) {
        return jwtTokenService.createToken(
                new AppUserPrincipal(7L, "user@iit.tn", "", role, 3L, "Jean Test", true));
    }

    @Test
    void bearerTokenAuthenticatesApiCall() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tokenFor(Role.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user@iit.tn"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void tokenCookieAuthenticatesApiCall() throws Exception {
        mvc.perform(get("/api/auth/me").cookie(new Cookie("ACCESS_TOKEN", tokenFor(Role.TEACHER))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TEACHER"));
    }

    @Test
    void roleFromTokenIsEnforced() throws Exception {
        mvc.perform(get("/api/admin/statistics").header("Authorization", "Bearer " + tokenFor(Role.STUDENT)))
                .andExpect(status().isForbidden());
    }

    @Test
    void forgedOrMissingTokenIsRejected() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerClientCanLogOutWithoutCsrfToken() throws Exception {
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + tokenFor(Role.ADMIN)))
                .andExpect(status().isNoContent());
    }

    @Test
    void cookieCarriedTokenStillNeedsCsrfForMutations() throws Exception {
        mvc.perform(post("/api/auth/logout").cookie(new Cookie("ACCESS_TOKEN", tokenFor(Role.ADMIN))))
                .andExpect(status().isForbidden());
    }
}
