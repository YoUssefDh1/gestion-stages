package tn.iit.gestionstages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.domain.ObservationType;
import tn.iit.gestionstages.repository.CompanyRepository;
import tn.iit.gestionstages.repository.StudentRepository;
import tn.iit.gestionstages.service.CompanyService;
import tn.iit.gestionstages.service.DeliverableService;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.MeetingService;
import tn.iit.gestionstages.service.MilestoneService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ProgressReportService;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.service.TeacherService;
import tn.iit.gestionstages.service.command.CompanyCommand;
import tn.iit.gestionstages.service.command.DeliverableCommand;
import tn.iit.gestionstages.service.command.InternshipCommand;
import tn.iit.gestionstages.service.command.MeetingCommand;
import tn.iit.gestionstages.service.command.MilestoneCommand;
import tn.iit.gestionstages.service.command.ObservationCommand;
import tn.iit.gestionstages.service.command.ProgressReportCommand;
import tn.iit.gestionstages.service.command.StudentCommand;
import tn.iit.gestionstages.service.command.TeacherCommand;
import tn.iit.gestionstages.service.impl.AccountProvisioner;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;
    private final InternshipService internshipService;
    private final MilestoneService milestoneService;
    private final MeetingService meetingService;
    private final ObservationService observationService;
    private final ProgressReportService progressReportService;
    private final DeliverableService deliverableService;
    private final AccountProvisioner accountProvisioner;

    @Value("${app.security.admin-password:admin123}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0 || companyRepository.count() > 0) {
            return;
        }
        accountProvisioner.createAdminAccount("admin@iit.tn", adminPassword);

        var teacher1 = teacherService.create(new TeacherCommand("Sami", "Ben Ali", "sami.benali@iit.tn", "Génie logiciel"));
        var teacher2 = teacherService.create(new TeacherCommand("Leila", "Karray", "leila.karray@iit.tn", "Réseaux"));

        var company1 = companyService.create(new CompanyCommand("Sofrecom", "Télécom", "Route Tunis", "Sfax", "Mme Karray", "rh@sofrecom.tn", "70111222"));
        var company2 = companyService.create(new CompanyCommand("Vermeg", "Banque/Finance", "Technopole", "Sfax", "M. Mansour", "rh@vermeg.tn", "70222333"));
        var company3 = companyService.create(new CompanyCommand("Telnet", "Ingénierie", "Charguia", "Tunis", "Mme Gharbi", "stage@telnet.tn", "70333444"));

        var s1 = studentService.create(new StudentCommand("Amira", "Trabelsi", "amira.trabelsi@iit.tn", "IIT-2026-001", "GL3"));
        var s2 = studentService.create(new StudentCommand("Youssef", "Dhahri", "youssef.dhahri@iit.tn", "IIT-2026-002", "GL3"));
        var s3 = studentService.create(new StudentCommand("Ines", "Bouazizi", "ines.bouazizi@iit.tn", "IIT-2026-003", "RSD3"));
        var s4 = studentService.create(new StudentCommand("Omar", "Jaziri", "omar.jaziri@iit.tn", "IIT-2026-004", "GL3"));
        var s5 = studentService.create(new StudentCommand("Nour", "Ben Salah", "nour.bensalah@iit.tn", "IIT-2026-005", "GL3"));
        studentService.assignSupervisor(s1.getId(), teacher1.getId());
        studentService.assignSupervisor(s2.getId(), teacher1.getId());
        studentService.assignSupervisor(s3.getId(), teacher2.getId());
        studentService.assignSupervisor(s4.getId(), teacher2.getId());

        var i1 = internshipService.create(new InternshipCommand("Plateforme de suivi des stages", "Application Spring Boot SSR + CSR",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), InternshipStatus.IN_PROGRESS, s1.getId(), company1.getId()));
        var i2 = internshipService.create(new InternshipCommand("Migration cloud", "Migration des services internes",
                LocalDate.of(2027, 1, 15), LocalDate.of(2027, 4, 30), InternshipStatus.COMPLETED, s2.getId(), company2.getId()));
        var i3 = internshipService.create(new InternshipCommand("Monitoring réseau", "Supervision et alertes",
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 6, 30), InternshipStatus.PLANNED, s3.getId(), company3.getId()));

        var m1 = milestoneService.create(i1.getId(), new MilestoneCommand("Analyse des besoins", "Rédiger le cahier des charges", LocalDate.of(2027, 2, 15)));
        milestoneService.validate(i1.getId(), m1.getId(), "Analyse validée");
        milestoneService.create(i1.getId(), new MilestoneCommand("Conception UML", "Diagrammes de cas d'utilisation", LocalDate.of(2027, 3, 15)));
        meetingService.schedule(i1.getId(), new MeetingCommand(LocalDateTime.of(2027, 3, 1, 10, 0), "Salle B12", "Point d'avancement"));
        var meetingDone = meetingService.schedule(i1.getId(), new MeetingCommand(LocalDateTime.of(2027, 2, 20, 14, 0), "Visio", "Revue du modèle"));
        meetingService.complete(i1.getId(), meetingDone.getId(), "Le modèle JPA est validé.");
        observationService.add(i1.getId(), new ObservationCommand(ObservationType.RECOMMENDATION, "Documenter les endpoints REST."));
        progressReportService.declare(i1.getId(), new ProgressReportCommand("Modèle JPA terminé.", 40));
        deliverableService.submit(i1.getId(), new DeliverableCommand("Dépôt Git", "https://github.com/example/stages", "Code source du projet"));

        var m2 = milestoneService.create(i2.getId(), new MilestoneCommand("Inventaire des applications", "Lister les services", LocalDate.of(2027, 2, 1)));
        milestoneService.validate(i2.getId(), m2.getId(), "Inventaire complet");
        milestoneService.create(i2.getId(), new MilestoneCommand("Plan de migration", "Planifier les étapes", LocalDate.of(2027, 3, 1)));
        meetingService.schedule(i2.getId(), new MeetingCommand(LocalDateTime.of(2027, 3, 10, 9, 30), "Visio", "Revue cloud"));
        observationService.add(i2.getId(), new ObservationCommand(ObservationType.OBSERVATION, "Les tests de charge sont satisfaisants."));
        progressReportService.declare(i2.getId(), new ProgressReportCommand("Migration terminée.", 100));
        deliverableService.submit(i2.getId(), new DeliverableCommand("Rapport de migration", "https://example.com/rapport-migration.pdf", "Rapport final"));

        milestoneService.create(i3.getId(), new MilestoneCommand("Architecture de supervision", "Choisir les outils", LocalDate.of(2027, 3, 15)));
        meetingService.schedule(i3.getId(), new MeetingCommand(LocalDateTime.of(2027, 3, 8, 11, 0), "Salle réseau", "Lancement du suivi"));
    }
}
