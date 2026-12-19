package tn.iit.gestionstages.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tn.iit.gestionstages.domain.Role;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenService jwtTokenService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            extractToken(request).ifPresent(token -> authenticateToken(token));
        }
        filterChain.doFilter(request, response);
    }

    /** True when the request authenticates with an {@code Authorization: Bearer} header. */
    public static boolean carriesBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(AUTHORIZATION);
        return authorization != null && authorization.startsWith(BEARER_PREFIX);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        if (carriesBearerToken(request)) {
            return Optional.of(request.getHeader(AUTHORIZATION).substring(BEARER_PREFIX.length()).trim())
                    .filter(value -> !value.isEmpty());
        }
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(jwtTokenService.getCookieName()) && !cookie.getValue().isBlank()) {
                return Optional.of(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    private void authenticateToken(String token) {
        try {
            Claims claims = jwtTokenService.parseToken(token);
            Role role = Role.valueOf(claims.get("role", String.class));
            Long userId = claims.get("userId", Number.class).longValue();
            Object personIdClaim = claims.get("personId");
            Long personId = personIdClaim instanceof Number number ? number.longValue() : null;
            String displayName = claims.get("displayName", String.class);
            AppUserPrincipal principal = new AppUserPrincipal(
                    userId, claims.getSubject(), "", role, personId, displayName, true);
            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            principal, null, principal.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (RuntimeException ignored) {
            SecurityContextHolder.clearContext();
        }
    }
}
