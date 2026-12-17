package tn.iit.gestionstages.web.api.teacher;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.api.dto.InternshipDetailResponse;

@RestController
@RequestMapping("/api/teacher/internships")
@RequiredArgsConstructor
public class TeacherInternshipApiController {

    private final InternshipService internshipService;

    @GetMapping("/{id}")
    public InternshipDetailResponse detail(
            @PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = internshipService.findSupervisedBy(id, principal.personId());
        return InternshipDetailResponse.from(internship);
    }
}
