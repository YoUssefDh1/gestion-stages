package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Internship;
import tn.iit.gestionstages.domain.Meeting;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.repository.MeetingRepository;
import tn.iit.gestionstages.service.MeetingService;
import tn.iit.gestionstages.service.command.MeetingCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class MeetingServiceImpl implements MeetingService {
    private final MeetingRepository meetingRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Meeting> findByInternship(Long internshipId) {
        return meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internshipId);
    }

    @Override
    public Meeting schedule(Long internshipId, MeetingCommand command) {
        Internship internship = requireInternship(internshipId);
        Meeting meeting = new Meeting();
        meeting.setScheduledAt(command.scheduledAt());
        meeting.setLocation(command.location());
        meeting.setAgenda(command.agenda());
        meeting.setInternship(internship);
        return meetingRepository.save(meeting);
    }

    @Override
    public Meeting complete(Long internshipId, Long meetingId, String summary) {
        Meeting meeting = requireChild(internshipId, meetingId);
        meeting.complete(summary);
        return meetingRepository.save(meeting);
    }

    @Override
    public Meeting cancel(Long internshipId, Long meetingId) {
        Meeting meeting = requireChild(internshipId, meetingId);
        meeting.cancel();
        return meetingRepository.save(meeting);
    }

    @Override
    public void delete(Long internshipId, Long meetingId) {
        meetingRepository.delete(requireChild(internshipId, meetingId));
    }

    private Internship requireInternship(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
    }

    private Meeting requireChild(Long internshipId, Long meetingId) {
        return meetingRepository.findByIdAndInternshipId(meetingId, internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion", meetingId));
    }
}
