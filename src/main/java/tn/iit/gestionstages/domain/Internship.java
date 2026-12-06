package tn.iit.gestionstages.domain;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

/**
 * Stage d'un étudiant dans une entreprise d'accueil.
 * Aggregate root of the follow-up data (milestones, meetings, observations, reports, deliverables).
 */
@Getter
@Setter
@Entity
@Table(name = "internships")
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InternshipStatus status = InternshipStatus.PLANNED;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dueDate ASC")
    private List<Milestone> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("scheduledAt DESC")
    private List<Meeting> meetings = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<ProgressReport> progressReports = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("submittedAt DESC")
    private List<Deliverable> deliverables = new ArrayList<>();

    public Teacher getSupervisor() {
        return student == null ? null : student.getSupervisor();
    }

    public boolean isSupervisedBy(Long teacherId) {
        Teacher supervisor = getSupervisor();
        return supervisor != null && Objects.equals(supervisor.getId(), teacherId);
    }

    /** Percentage of milestones validated by the supervisor (0 when there is none). */
    public int getValidatedProgress() {
        if (milestones.isEmpty()) {
            return 0;
        }
        long validated = milestones.stream().filter(Milestone::isValidated).count();
        return (int) Math.round(validated * 100.0 / milestones.size());
    }

    /** Last progress declared by the student (0 when nothing was declared yet). */
    public int getLatestDeclaredProgress() {
        return progressReports.stream()
                .max((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .map(ProgressReport::getDeclaredProgress)
                .orElse(0);
    }
}
