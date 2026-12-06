package tn.iit.gestionstages.web.ssr.teacher;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.StudentService;

/** "Consulter les étudiants affectés". */
@Controller
@RequiredArgsConstructor
public class TeacherDashboardController {

    private final StudentService studentService;

    @GetMapping("/teacher")
    public String dashboard(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("students", studentService.findBySupervisor(principal.personId()));
        return "teacher/dashboard";
    }
}
