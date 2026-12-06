package tn.iit.gestionstages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.exception.BusinessRuleException;

/** Réunion de suivi entre l'encadrant et l'étudiant. */
@Getter
@Setter
@Entity
@Table(name = "meetings")
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    /** Salle ou lien de visioconférence. */
    @Column(length = 200)
    private String location;

    @Column(length = 1000)
    private String agenda;

    /** Compte rendu, renseigné une fois la réunion effectuée. */
    @Column(length = 2000)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MeetingStatus status = MeetingStatus.PLANNED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    public void complete(String summary) {
        requirePlanned();
        this.summary = summary;
        this.status = MeetingStatus.DONE;
    }

    public void cancel() {
        requirePlanned();
        this.status = MeetingStatus.CANCELLED;
    }

    public boolean isPlanned() {
        return status == MeetingStatus.PLANNED;
    }

    private void requirePlanned() {
        if (!isPlanned()) {
            throw new BusinessRuleException("Seule une réunion planifiée peut être modifiée.");
        }
    }
}
