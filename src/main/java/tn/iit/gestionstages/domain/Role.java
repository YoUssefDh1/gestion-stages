package tn.iit.gestionstages.domain;

public enum Role {
    ADMIN,
    TEACHER,
    STUDENT;

    /** Spring Security authority name, e.g. {@code ROLE_ADMIN}. */
    public String authority() {
        return "ROLE_" + name();
    }
}
