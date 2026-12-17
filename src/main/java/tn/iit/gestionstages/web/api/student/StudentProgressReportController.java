package tn.iit.gestionstages.web.api.student;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.ProgressReportService;
import tn.iit.gestionstages.web.api.dto.ProgressReportRequest;
import tn.iit.gestionstages.web.api.dto.ProgressReportResponse;

@RestController
@RequestMapping("/api/student/progress-reports")
@RequiredArgsConstructor
public class StudentProgressReportController {

    private final InternshipService internshipService;
    private final ProgressReportService progressReportService;

    @GetMapping
    public List<ProgressReportResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = requireInternship(principal);
        return progressReportService.findByInternship(internship.getId()).stream()
                .map(ProgressReportResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ProgressReportResponse> declare(
            @Valid @RequestBody ProgressReportRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = requireInternship(principal);
        var created = progressReportService.declare(internship.getId(), request.toCommand());
        return ResponseEntity.created(URI.create("/api/student/internship"))
                .body(ProgressReportResponse.from(created));
    }

    private tn.iit.gestionstages.domain.Internship requireInternship(AppUserPrincipal principal) {
        return internshipService.findByStudent(principal.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", principal.personId()));
    }
}
