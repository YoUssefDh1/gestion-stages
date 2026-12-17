package tn.iit.gestionstages.web.api.teacher;

import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.MilestoneService;
import tn.iit.gestionstages.web.api.dto.MilestoneRequest;
import tn.iit.gestionstages.web.api.dto.MilestoneResponse;
import tn.iit.gestionstages.web.api.dto.ReviewRequest;

@RestController
@RequestMapping("/api/teacher/internships/{internshipId}/milestones")
@RequiredArgsConstructor
public class TeacherMilestoneApiController {

    private final InternshipService internshipService;
    private final MilestoneService milestoneService;

    @PostMapping
    public ResponseEntity<MilestoneResponse> create(
            @PathVariable Long internshipId,
            @Valid @RequestBody MilestoneRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        var created = milestoneService.create(internshipId, request.toCommand());
        return ResponseEntity.created(URI.create("/api/teacher/internships/" + internshipId))
                .body(MilestoneResponse.from(created));
    }

    @PostMapping("/{milestoneId}/validate")
    public MilestoneResponse validate(
            @PathVariable Long internshipId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        return MilestoneResponse.from(
                milestoneService.validate(internshipId, milestoneId, request.feedback()));
    }

    @PostMapping("/{milestoneId}/reject")
    public MilestoneResponse reject(
            @PathVariable Long internshipId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        return MilestoneResponse.from(
                milestoneService.reject(internshipId, milestoneId, request.feedback()));
    }

    @DeleteMapping("/{milestoneId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long internshipId,
            @PathVariable Long milestoneId,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        milestoneService.delete(internshipId, milestoneId);
        return ResponseEntity.noContent().build();
    }

    private void requireSupervised(Long internshipId, AppUserPrincipal principal) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
    }
}
