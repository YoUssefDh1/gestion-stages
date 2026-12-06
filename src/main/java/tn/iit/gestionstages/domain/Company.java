package tn.iit.gestionstages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** Entreprise d'accueil. */
@Getter
@Setter
@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(length = 80)
    private String sector;

    @Column(length = 200)
    private String address;

    @Column(length = 80)
    private String city;

    @Column(length = 120)
    private String contactName;

    @Column(length = 120)
    private String contactEmail;

    @Column(length = 30)
    private String contactPhone;

    @OneToMany(mappedBy = "company")
    private List<Internship> internships = new ArrayList<>();
}
