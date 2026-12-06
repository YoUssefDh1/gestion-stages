package tn.iit.gestionstages.web.ssr.student;

import static tn.iit.gestionstages.web.ssr.common.FlashMessages.error;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

final class StudentRoutes {

    private StudentRoutes() {
    }

    /** Pages that need an internship send the student back home when none is assigned yet. */
    static String redirectHomeWithoutInternship(RedirectAttributes redirect) {
        error(redirect, "Aucun stage ne vous est encore affecté.");
        return "redirect:/student";
    }
}
