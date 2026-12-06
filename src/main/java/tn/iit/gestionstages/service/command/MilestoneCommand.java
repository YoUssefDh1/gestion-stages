package tn.iit.gestionstages.service.command;

import java.time.LocalDate;

public record MilestoneCommand(String title, String description, LocalDate dueDate) {
}
