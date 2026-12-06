package tn.iit.gestionstages.domain;

public enum ObservationType {
    OBSERVATION("Observation"),
    RECOMMENDATION("Recommandation");

    private final String label;

    ObservationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
