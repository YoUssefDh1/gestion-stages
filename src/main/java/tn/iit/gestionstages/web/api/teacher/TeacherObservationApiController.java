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
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.web.api.dto.ObservationRequest;
import tn.iit.gestionstages.web.api.dto.ObservationResponse;

@RestController
@RequestMapping("/api/teacher/internships/{internshipId}/observations")
@RequiredArgsConstructor
public class TeacherObservationApiController {

    private final InternshipService internshipService;
    private final ObservationService observationService;

    @PostMapping
    public ResponseEntity<ObservationResponse> add(
            @PathVariable Long internshipId,
            @Valid @RequestBody ObservationRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        var created = observationService.add(internshipId, request.toCommand());
        return ResponseEntity.created(URI.create("/api/teacher/internships/" + internshipId))
                .body(ObservationResponse.from(created));
    }

    @DeleteMapping("/{observationId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long internshipId,
            @PathVariable Long observationId,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        observationService.delete(internshipId, observationId);
        return ResponseEntity.noContent().build();
    }

    private void requireSupervised(Long internshipId, AppUserPrincipal principal) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
    }
}
