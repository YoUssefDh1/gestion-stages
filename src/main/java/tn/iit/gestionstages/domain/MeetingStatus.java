package tn.iit.gestionstages.domain;

public enum MeetingStatus {
    PLANNED("Planifiée"),
    DONE("Effectuée"),
    CANCELLED("Annulée");

    private final String label;

    MeetingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
