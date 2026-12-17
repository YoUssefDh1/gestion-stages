package tn.iit.gestionstages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.domain.Meeting;

public record MeetingResponse(
        Long id,
        LocalDateTime scheduledAt,
        String location,
        String agenda,
        String summary,
        String status,
        String statusLabel) {

    public static MeetingResponse from(Meeting meeting) {
        return new MeetingResponse(
                meeting.getId(),
                meeting.getScheduledAt(),
                meeting.getLocation(),
                meeting.getAgenda(),
                meeting.getSummary(),
                meeting.getStatus().name(),
                meeting.getStatus().getLabel());
    }
}
