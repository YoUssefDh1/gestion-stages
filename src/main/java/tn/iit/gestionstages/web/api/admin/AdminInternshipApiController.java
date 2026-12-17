package tn.iit.gestionstages.web.api.admin;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.web.api.dto.InternshipCreateRequest;
import tn.iit.gestionstages.web.api.dto.InternshipDetailResponse;
import tn.iit.gestionstages.web.api.dto.InternshipSummaryResponse;
import tn.iit.gestionstages.web.api.dto.InternshipUpdateRequest;

@RestController
@RequestMapping("/api/admin/internships")
@RequiredArgsConstructor
public class AdminInternshipApiController {

    private final InternshipService internshipService;

    @GetMapping
    public List<InternshipSummaryResponse> list() {
        return internshipService.findAll().stream().map(InternshipSummaryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public InternshipDetailResponse detail(@PathVariable Long id) {
        return InternshipDetailResponse.from(internshipService.findById(id));
    }

    @PostMapping
    public ResponseEntity<InternshipDetailResponse> create(
            @Valid @RequestBody InternshipCreateRequest request) {
        var created = internshipService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/admin/internships/" + created.getId()))
                .body(InternshipDetailResponse.from(created));
    }

    @PutMapping("/{id}")
    public InternshipDetailResponse update(
            @PathVariable Long id, @Valid @RequestBody InternshipUpdateRequest request) {
        return InternshipDetailResponse.from(internshipService.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        internshipService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
