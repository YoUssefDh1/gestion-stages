package tn.iit.gestionstages.web.ssr.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.service.StatisticsService;

@Controller
@RequiredArgsConstructor
public class AdminDashboardController {

    private final StatisticsService statisticsService;

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("stats", statisticsService.compute());
        model.addAttribute("statuses", InternshipStatus.values());
        return "admin/dashboard";
    }
}
