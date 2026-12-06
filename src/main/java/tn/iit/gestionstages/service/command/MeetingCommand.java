package tn.iit.gestionstages.service.command;

import java.time.LocalDateTime;

public record MeetingCommand(LocalDateTime scheduledAt, String location, String agenda) {
}
