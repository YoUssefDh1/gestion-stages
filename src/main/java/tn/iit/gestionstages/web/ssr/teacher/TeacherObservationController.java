package tn.iit.gestionstages.web.ssr.teacher;

import static tn.iit.gestionstages.web.ssr.common.FlashMessages.firstError;
import static tn.iit.gestionstages.web.ssr.common.FlashMessages.success;
import static tn.iit.gestionstages.web.ssr.teacher.TeacherRoutes.redirectToInternship;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.web.ssr.form.ObservationForm;

/** "Ajouter des observations et des recommandations". */
@Controller
@RequestMapping("/teacher/internships/{internshipId}/observations")
@RequiredArgsConstructor
public class TeacherObservationController {

    private final InternshipService internshipService;
    private final ObservationService observationService;

    @PostMapping
    public String add(@PathVariable Long internshipId, @AuthenticationPrincipal AppUserPrincipal principal,
                      @Valid @ModelAttribute("observationForm") ObservationForm form, BindingResult bindingResult,
                      RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            observationService.add(internshipId, form.toCommand());
            success(redirect, form.getType().getLabel() + " ajoutée.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{observationId}/delete")
    public String delete(@PathVariable Long internshipId, @PathVariable Long observationId,
                         @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        observationService.delete(internshipId, observationId);
        success(redirect, "Supprimée.");
        return redirectToInternship(internshipId);
    }
}
