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
import tn.iit.gestionstages.service.MilestoneService;
import tn.iit.gestionstages.web.ssr.form.MilestoneForm;
import tn.iit.gestionstages.web.ssr.form.ReviewForm;

/** "Valider les étapes de progression du stage". */
@Controller
@RequestMapping("/teacher/internships/{internshipId}/milestones")
@RequiredArgsConstructor
public class TeacherMilestoneController {

    private final InternshipService internshipService;
    private final MilestoneService milestoneService;

    @PostMapping
    public String create(@PathVariable Long internshipId, @AuthenticationPrincipal AppUserPrincipal principal,
                         @Valid @ModelAttribute("milestoneForm") MilestoneForm form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            milestoneService.create(internshipId, form.toCommand());
            success(redirect, "Étape ajoutée.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{milestoneId}/validate")
    public String validate(@PathVariable Long internshipId, @PathVariable Long milestoneId,
                           @AuthenticationPrincipal AppUserPrincipal principal,
                           @Valid @ModelAttribute ReviewForm form, BindingResult bindingResult,
                           RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            milestoneService.validate(internshipId, milestoneId, form.getFeedback());
            success(redirect, "Étape validée.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{milestoneId}/reject")
    public String reject(@PathVariable Long internshipId, @PathVariable Long milestoneId,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         @Valid @ModelAttribute ReviewForm form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            milestoneService.reject(internshipId, milestoneId, form.getFeedback());
            success(redirect, "Étape renvoyée à l'étudiant.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{milestoneId}/delete")
    public String delete(@PathVariable Long internshipId, @PathVariable Long milestoneId,
                         @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        milestoneService.delete(internshipId, milestoneId);
        success(redirect, "Étape supprimée.");
        return redirectToInternship(internshipId);
    }
}
