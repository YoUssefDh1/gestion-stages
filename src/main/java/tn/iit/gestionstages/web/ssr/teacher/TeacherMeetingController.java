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
import tn.iit.gestionstages.service.MeetingService;
import tn.iit.gestionstages.web.ssr.form.MeetingForm;
import tn.iit.gestionstages.web.ssr.form.MeetingReportForm;

/** "Gérer les réunions de suivi". */
@Controller
@RequestMapping("/teacher/internships/{internshipId}/meetings")
@RequiredArgsConstructor
public class TeacherMeetingController {

    private final InternshipService internshipService;
    private final MeetingService meetingService;

    @PostMapping
    public String schedule(@PathVariable Long internshipId, @AuthenticationPrincipal AppUserPrincipal principal,
                           @Valid @ModelAttribute("meetingForm") MeetingForm form, BindingResult bindingResult,
                           RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            meetingService.schedule(internshipId, form.toCommand());
            success(redirect, "Réunion planifiée.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{meetingId}/complete")
    public String complete(@PathVariable Long internshipId, @PathVariable Long meetingId,
                           @AuthenticationPrincipal AppUserPrincipal principal,
                           @Valid @ModelAttribute MeetingReportForm form, BindingResult bindingResult,
                           RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        if (bindingResult.hasErrors()) {
            firstError(redirect, bindingResult);
        } else {
            meetingService.complete(internshipId, meetingId, form.getSummary().trim());
            success(redirect, "Compte rendu enregistré.");
        }
        return redirectToInternship(internshipId);
    }

    @PostMapping("/{meetingId}/cancel")
    public String cancel(@PathVariable Long internshipId, @PathVariable Long meetingId,
                         @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
        meetingService.cancel(internshipId, meetingId);
        success(redirect, "Réunion annulée.");
        return redirectToInternship(internshipId);
    }
}
