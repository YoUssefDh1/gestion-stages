package tn.iit.gestionstages.web.ssr.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestionstages.security.AppUserPrincipal;

@Controller
public class HomeController {

    /** Sends each user to the home page of their own space. */
    @GetMapping("/")
    public String home(@AuthenticationPrincipal AppUserPrincipal principal) {
        return switch (principal.role()) {
            case ADMIN -> "redirect:/admin";
            case TEACHER -> "redirect:/teacher";
            case STUDENT -> "redirect:/student";
        };
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        boolean alreadyLoggedIn = authentication != null && authentication.isAuthenticated();
        return alreadyLoggedIn ? "redirect:/" : "login";
    }
}
