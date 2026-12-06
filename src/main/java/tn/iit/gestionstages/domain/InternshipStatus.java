package tn.iit.gestionstages.domain;

public enum InternshipStatus {
    PLANNED("Planifié"),
    IN_PROGRESS("En cours"),
    COMPLETED("Terminé"),
    CANCELLED("Annulé");

    private final String label;

    InternshipStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
