package tn.iit.gestionstages.web.api.student;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.DeliverableService;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.api.dto.DeliverableRequest;
import tn.iit.gestionstages.web.api.dto.DeliverableResponse;

@RestController
@RequestMapping("/api/student/deliverables")
@RequiredArgsConstructor
public class StudentDeliverableApiController {

    private final InternshipService internshipService;
    private final DeliverableService deliverableService;

    @GetMapping
    public List<DeliverableResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = requireInternship(principal);
        return deliverableService.findByInternship(internship.getId()).stream()
                .map(DeliverableResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<DeliverableResponse> submit(
            @Valid @RequestBody DeliverableRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = requireInternship(principal);
        var created = deliverableService.submit(internship.getId(), request.toCommand());
        return ResponseEntity.created(URI.create("/api/student/internship"))
                .body(DeliverableResponse.from(created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal) {
        var internship = requireInternship(principal);
        deliverableService.delete(internship.getId(), id);
        return ResponseEntity.noContent().build();
    }

    private tn.iit.gestionstages.domain.Internship requireInternship(AppUserPrincipal principal) {
        return internshipService.findByStudent(principal.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", principal.personId()));
    }
}
