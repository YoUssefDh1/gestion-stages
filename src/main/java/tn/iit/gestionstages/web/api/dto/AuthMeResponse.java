package tn.iit.gestionstages.web.api.dto;

import org.springframework.security.web.csrf.CsrfToken;
import tn.iit.gestionstages.domain.Role;
import tn.iit.gestionstages.security.AppUserPrincipal;

public record AuthMeResponse(
        Long userId,
        String username,
        String displayName,
        Role role,
        Long personId,
        String csrfHeaderName,
        String csrfToken) {

    public static AuthMeResponse from(AppUserPrincipal principal, CsrfToken csrfToken) {
        return new AuthMeResponse(
                principal.userId(),
                principal.username(),
                principal.displayName(),
                principal.role(),
                principal.personId(),
                csrfToken.getHeaderName(),
                csrfToken.getToken());
    }
}
