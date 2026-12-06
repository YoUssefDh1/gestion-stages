package tn.iit.gestionstages.web.ssr.common;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

/**
 * Error handling for the server-rendered UI only.
 * The REST API has its own handler returning JSON, so the two front-ends never interfere.
 */
@ControllerAdvice(basePackages = "tn.iit.gestionstages.web.ssr")
public class SsrExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView notFound(ResourceNotFoundException exception) {
        return errorPage("error/404", HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * A refused action (POST) sends the user back to the page they came from with the reason;
     * anything else shows the generic business error page.
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ModelAndView businessRule(BusinessRuleException exception, HttpServletRequest request) {
        Optional<String> previousPage = HttpMethod.POST.matches(request.getMethod())
                ? sameSitePath(request.getHeader(HttpHeaders.REFERER))
                : Optional.empty();
        if (previousPage.isEmpty()) {
            return errorPage("error/business", HttpStatus.CONFLICT, exception.getMessage());
        }
        RequestContextUtils.getOutputFlashMap(request).put(FlashMessages.ERROR, exception.getMessage());
        return new ModelAndView("redirect:" + previousPage.get());
    }

    private ModelAndView errorPage(String view, HttpStatus status, String message) {
        ModelAndView page = new ModelAndView(view, status);
        page.addObject("message", message);
        return page;
    }

    /** Keeps only the path of the Referer so we can never redirect to another site. */
    private Optional<String> sameSitePath(String referer) {
        if (referer == null || referer.isBlank()) {
            return Optional.empty();
        }
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            if (path == null || !path.startsWith("/") || path.startsWith("//")) {
                return Optional.empty();
            }
            return Optional.of(uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
