package tn.iit.gestionstages.web.api.teacher;

import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.MeetingService;
import tn.iit.gestionstages.web.api.dto.MeetingReportRequest;
import tn.iit.gestionstages.web.api.dto.MeetingRequest;
import tn.iit.gestionstages.web.api.dto.MeetingResponse;

@RestController
@RequestMapping("/api/teacher/internships/{internshipId}/meetings")
@RequiredArgsConstructor
public class TeacherMeetingApiController {

    private final InternshipService internshipService;
    private final MeetingService meetingService;

    @PostMapping
    public ResponseEntity<MeetingResponse> schedule(
            @PathVariable Long internshipId,
            @Valid @RequestBody MeetingRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        var created = meetingService.schedule(internshipId, request.toCommand());
        return ResponseEntity.created(URI.create("/api/teacher/internships/" + internshipId))
                .body(MeetingResponse.from(created));
    }

    @PostMapping("/{meetingId}/complete")
    public MeetingResponse complete(
            @PathVariable Long internshipId,
            @PathVariable Long meetingId,
            @Valid @RequestBody MeetingReportRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        return MeetingResponse.from(meetingService.complete(internshipId, meetingId, request.summary()));
    }

    @PostMapping("/{meetingId}/cancel")
    public MeetingResponse cancel(
            @PathVariable Long internshipId,
            @PathVariable Long meetingId,
            @AuthenticationPrincipal AppUserPrincipal principal) {
        requireSupervised(internshipId, principal);
        return MeetingResponse.from(meetingService.cancel(internshipId, meetingId));
    }

    private void requireSupervised(Long internshipId, AppUserPrincipal principal) {
        internshipService.findSupervisedBy(internshipId, principal.personId());
    }
}
