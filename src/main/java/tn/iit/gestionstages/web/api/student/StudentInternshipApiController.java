package tn.iit.gestionstages.web.api.student;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.api.dto.InternshipDetailResponse;

@RestController
@RequestMapping("/api/student/internship")
public class StudentInternshipApiController {

    private final InternshipService internshipService;

    public StudentInternshipApiController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    @GetMapping
    public InternshipDetailResponse detail(@AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = internshipService.findByStudent(principal.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", principal.personId()));
        return InternshipDetailResponse.from(internship);
    }
}
