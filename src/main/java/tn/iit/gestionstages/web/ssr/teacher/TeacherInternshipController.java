package tn.iit.gestionstages.web.ssr.teacher;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.ssr.form.MeetingForm;
import tn.iit.gestionstages.web.ssr.form.MilestoneForm;
import tn.iit.gestionstages.web.ssr.form.ObservationForm;

/** Follow-up page of one supervised internship; the actions are handled by the dedicated controllers. */
@Controller
@RequiredArgsConstructor
public class TeacherInternshipController {

    private final InternshipService internshipService;

    @GetMapping("/teacher/internships/{id}")
    public String followUp(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("internship", internshipService.findSupervisedBy(id, principal.personId()));
        model.addAttribute("milestoneForm", new MilestoneForm());
        model.addAttribute("meetingForm", new MeetingForm());
        model.addAttribute("observationForm", new ObservationForm());
        model.addAttribute("observationTypes", ObservationType.values());
        return "teacher/internship";
    }
}
