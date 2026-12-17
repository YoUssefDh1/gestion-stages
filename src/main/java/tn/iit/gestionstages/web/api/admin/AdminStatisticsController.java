package tn.iit.gestionstages.web.api.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.service.StatisticsService;
import tn.iit.gestionstages.web.api.dto.InternshipStatisticsResponse;

@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public InternshipStatisticsResponse statistics() {
        return InternshipStatisticsResponse.from(statisticsService.compute());
    }
}
