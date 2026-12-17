package tn.iit.gestionstages.web.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import tn.iit.gestionstages.service.command.MeetingCommand;

public record MeetingRequest(
        @NotNull(message = "La date de la réunion est obligatoire") LocalDateTime scheduledAt,
        @Size(max = 200) String location,
        @Size(max = 1000) String agenda) {

    public MeetingCommand toCommand() {
        return new MeetingCommand(scheduledAt, location, agenda);
    }
}
