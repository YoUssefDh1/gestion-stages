package tn.iit.gestionstages.domain;

public enum MilestoneStatus {
    PENDING("En attente"),
    VALIDATED("Validée"),
    REJECTED("À revoir");

    private final String label;

    MilestoneStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
