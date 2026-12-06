package tn.iit.gestionstages.web.ssr.student;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;

/** "Consulter les informations de son stage" and "Consulter les observations de son encadrant". */
@Controller
@RequiredArgsConstructor
public class StudentSpaceController {

    private final InternshipService internshipService;

    @GetMapping("/student")
    public String overview(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("internship", internshipService.findByStudent(principal.personId()).orElse(null));
        return "student/overview";
    }
}
