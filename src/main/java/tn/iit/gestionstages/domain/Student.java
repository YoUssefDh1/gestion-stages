package tn.iit.gestionstages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "students")
public class Student extends Person {

    /** Matricule, unique per student. */
    @Column(nullable = false, unique = true, length = 30)
    private String studentNumber;

    /** Filière / niveau, e.g. "GL3". */
    @Column(length = 80)
    private String program;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private Teacher supervisor;

    @OneToOne(mappedBy = "student", fetch = FetchType.LAZY)
    private Internship internship;

    public boolean hasSupervisor() {
        return supervisor != null;
    }

    public boolean hasInternship() {
        return internship != null;
    }
}
