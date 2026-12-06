package tn.iit.gestionstages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teachers")
public class Teacher extends Person {

    @Column(length = 120)
    private String department;

    @OneToMany(mappedBy = "supervisor")
    @OrderBy("lastName ASC")
    private List<Student> students = new ArrayList<>();
}
