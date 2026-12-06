package tn.iit.gestionstages.web.ssr.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Exposes the current path so the navbar can highlight the active entry. */
@ControllerAdvice(basePackages = "tn.iit.gestionstages.web.ssr")
public class NavigationModelAdvice {

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
