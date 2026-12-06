package tn.iit.gestionstages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Login account. An ADMIN has no linked person; a TEACHER is linked to a {@link Teacher},
 * a STUDENT to a {@link Student}.
 */
@Getter
@Setter
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @OneToOne
    @JoinColumn(name = "teacher_id", unique = true)
    private Teacher teacher;

    @OneToOne
    @JoinColumn(name = "student_id", unique = true)
    private Student student;

    /** Id of the linked teacher or student, {@code null} for an admin. */
    public Long getPersonId() {
        return switch (role) {
            case TEACHER -> teacher == null ? null : teacher.getId();
            case STUDENT -> student == null ? null : student.getId();
            case ADMIN -> null;
        };
    }

    public String getDisplayName() {
        return switch (role) {
            case TEACHER -> teacher == null ? username : teacher.getFullName();
            case STUDENT -> student == null ? username : student.getFullName();
            case ADMIN -> "Administrateur";
        };
    }
}
