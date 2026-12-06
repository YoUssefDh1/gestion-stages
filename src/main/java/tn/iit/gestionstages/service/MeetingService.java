package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Meeting;
import tn.iit.gestionstages.service.command.MeetingCommand;

/** Same ownership rule as {@link MilestoneService}. */
public interface MeetingService {

    List<Meeting> findByInternship(Long internshipId);

    Meeting schedule(Long internshipId, MeetingCommand command);

    /** Marks the meeting as done and stores its minutes. */
    Meeting complete(Long internshipId, Long meetingId, String summary);

    Meeting cancel(Long internshipId, Long meetingId);

    void delete(Long internshipId, Long meetingId);
}
