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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.ProgressReportService;
import tn.iit.gestionstages.web.ssr.form.ProgressReportForm;

/** "Déclarer l'avancement de ses travaux". */
@Controller
@RequestMapping("/student/progress")
@RequiredArgsConstructor
public class StudentProgressController {

    private static final String VIEW = "student/progress";

    private final InternshipService internshipService;
    private final ProgressReportService progressReportService;

    @GetMapping
    public String page(@AuthenticationPrincipal AppUserPrincipal principal, Model model, RedirectAttributes redirect) {
        Optional<Internship> internship = internshipService.findByStudent(principal.personId());
        if (internship.isEmpty()) {
            return redirectHomeWithoutInternship(redirect);
        }
        model.addAttribute("internship", internship.get());
        model.addAttribute("progressForm", new ProgressReportForm());
        return VIEW;
    }

    @PostMapping
    public String declare(@AuthenticationPrincipal AppUserPrincipal principal,
                          @Valid @ModelAttribute("progressForm") ProgressReportForm form, BindingResult bindingResult,
                          Model model, RedirectAttributes redirect) {
        Optional<Internship> internship = internshipService.findByStudent(principal.personId());
        if (internship.isEmpty()) {
            return redirectHomeWithoutInternship(redirect);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("internship", internship.get());
            return VIEW;
        }
        progressReportService.declare(internship.get().getId(), form.toCommand());
        success(redirect, "Avancement déclaré. Votre encadrant peut le consulter.");
        return "redirect:/student/progress";
    }
}
