package tn.iit.gestionstages.web.ssr.common;

import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Post/Redirect/Get helpers: messages survive the redirect and are shown once by the layout.
 */
public final class FlashMessages {

    public static final String SUCCESS = "successMessage";
    public static final String ERROR = "errorMessage";

    private FlashMessages() {
    }

    public static void success(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute(SUCCESS, message);
    }

    public static void error(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute(ERROR, message);
    }

    /** Shows the first validation error, used by pages that hold several small forms. */
    public static void firstError(RedirectAttributes redirect, BindingResult bindingResult) {
        String message = bindingResult.getAllErrors().stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse("Formulaire invalide");
        error(redirect, message);
    }
}
