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
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import tn.iit.gestionstages.exception.BusinessRuleException;

/** Étape de progression du stage, validée par l'encadrant. */
@Getter
@Setter
@Entity
@Table(name = "milestones")
public class Milestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String description;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MilestoneStatus status = MilestoneStatus.PENDING;

    /** Commentaire de l'encadrant lors de la validation / du rejet. */
    @Column(length = 1000)
    private String feedback;

    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    public void validate(String feedback) {
        review(MilestoneStatus.VALIDATED, feedback);
    }

    public void reject(String feedback) {
        review(MilestoneStatus.REJECTED, feedback);
    }

    public boolean isValidated() {
        return status == MilestoneStatus.VALIDATED;
    }

    private void review(MilestoneStatus newStatus, String feedback) {
        if (isValidated()) {
            throw new BusinessRuleException("Cette étape est déjà validée.");
        }
        this.status = newStatus;
        this.feedback = feedback;
        this.reviewedAt = LocalDateTime.now();
    }
}
