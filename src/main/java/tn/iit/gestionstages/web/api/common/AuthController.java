package tn.iit.gestionstages.web.api.common;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.web.api.dto.AuthMeResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public AuthMeResponse me(@AuthenticationPrincipal AppUserPrincipal principal, CsrfToken csrfToken) {
        return AuthMeResponse.from(principal, csrfToken);
    }
}
