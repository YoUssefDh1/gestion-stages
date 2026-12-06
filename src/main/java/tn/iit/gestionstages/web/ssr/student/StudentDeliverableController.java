package tn.iit.gestionstages.web.ssr.student;

import static tn.iit.gestionstages.web.ssr.common.FlashMessages.success;
import static tn.iit.gestionstages.web.ssr.student.StudentRoutes.redirectHomeWithoutInternship;

import jakarta.validation.Valid;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.DeliverableService;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.ssr.form.DeliverableForm;

/** "Déposer les informations ou liens vers ses livrables". */
@Controller
@RequestMapping("/student/deliverables")
@RequiredArgsConstructor
public class StudentDeliverableController {

    private static final String VIEW = "student/deliverables";
    private static final String PAGE_REDIRECT = "redirect:/student/deliverables";

    private final InternshipService internshipService;
    private final DeliverableService deliverableService;

    @GetMapping
    public String page(@AuthenticationPrincipal AppUserPrincipal principal, Model model, RedirectAttributes redirect) {
        Optional<Internship> internship = internshipService.findByStudent(principal.personId());
        if (internship.isEmpty()) {
            return redirectHomeWithoutInternship(redirect);
        }
        model.addAttribute("internship", internship.get());
        model.addAttribute("deliverableForm", new DeliverableForm());
        return VIEW;
    }

    @PostMapping
    public String submit(@AuthenticationPrincipal AppUserPrincipal principal,
                         @Valid @ModelAttribute("deliverableForm") DeliverableForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        Optional<Internship> internship = internshipService.findByStudent(principal.personId());
        if (internship.isEmpty()) {
            return redirectHomeWithoutInternship(redirect);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("internship", internship.get());
            return VIEW;
        }
        deliverableService.submit(internship.get().getId(), form.toCommand());
        success(redirect, "Livrable déposé.");
        return PAGE_REDIRECT;
    }

    @PostMapping("/{deliverableId}/delete")
    public String delete(@PathVariable Long deliverableId, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        Optional<Internship> internship = internshipService.findByStudent(principal.personId());
        if (internship.isEmpty()) {
            return redirectHomeWithoutInternship(redirect);
        }
        deliverableService.delete(internship.get().getId(), deliverableId);
        success(redirect, "Livrable retiré.");
        return PAGE_REDIRECT;
    }
}
