package tn.iit.gestionstages.web.api.common;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.security.JwtTokenService;
import tn.iit.gestionstages.web.api.dto.AuthMeResponse;
import tn.iit.gestionstages.web.api.dto.LoginRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenService jwtTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @GetMapping("/me")
    public AuthMeResponse me(@AuthenticationPrincipal AppUserPrincipal principal, CsrfToken csrfToken) {
        return AuthMeResponse.from(principal, csrfToken);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthMeResponse> login(
            @Valid @RequestBody LoginRequest request,
            CsrfToken csrfToken) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username(), request.password()));
        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        String token = jwtTokenService.createToken(principal);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtTokenService.createCookie(token).toString())
                .body(AuthMeResponse.from(principal, csrfToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, jwtTokenService.clearCookie().toString())
                .build();
    }
}
