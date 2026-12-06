package tn.iit.gestionstages.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.gestionstages.domain.AppUser;
import tn.iit.gestionstages.domain.Role;

/**
 * Authenticated user stored in the security context.
 * Controllers read it with {@code @AuthenticationPrincipal AppUserPrincipal principal}.
 *
 * @param personId id of the linked teacher or student, {@code null} for an admin
 */
public record AppUserPrincipal(
        Long userId,
        String username,
        String password,
        Role role,
        Long personId,
        String displayName,
        boolean enabled) implements UserDetails {

    public static AppUserPrincipal from(AppUser user) {
        return new AppUserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getRole(),
                user.getPersonId(),
                user.getDisplayName(),
                user.isEnabled());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.authority()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /** Exposed as a bean property so Thymeleaf can read {@code principal.displayName}. */
    public String getDisplayName() {
        return displayName;
    }
}
