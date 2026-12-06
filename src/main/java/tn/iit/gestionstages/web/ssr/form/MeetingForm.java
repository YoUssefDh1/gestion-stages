package tn.iit.gestionstages.web.ssr.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import tn.iit.gestionstages.service.command.MeetingCommand;

@Getter
@Setter
public class MeetingForm {

    /** Pattern matching the value sent by an {@code <input type="datetime-local">}. */
    @NotNull(message = "La date de la réunion est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime scheduledAt;

    @Size(max = 200)
    private String location;

    @Size(max = 1000)
    private String agenda;

    public MeetingCommand toCommand() {
        return new MeetingCommand(scheduledAt, location, agenda);
    }
}
