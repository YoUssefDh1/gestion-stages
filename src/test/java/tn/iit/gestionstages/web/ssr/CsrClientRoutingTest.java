package tn.iit.gestionstages.web.ssr;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tn.iit.gestionstages.web.ssr.SsrTestData.asStudent;

import org.junit.jupiter.api.Test;

/** The "Version CSR" link of the SSR navbar must open the single-page application. */
class CsrClientRoutingTest extends SsrWebTestSupport {

    @Test
    void csrEntryPointsServeTheApplicationShell() throws Exception {
        mvc.perform(get("/app/").with(asStudent()))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/app/index.html"));
        mvc.perform(get("/app").with(asStudent()))
                .andExpect(forwardedUrl("/app/index.html"));
    }

    @Test
    void csrClientRequiresLogin() throws Exception {
        mvc.perform(get("/app/"))
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
