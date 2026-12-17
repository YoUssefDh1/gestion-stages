package tn.iit.gestionstages.web.api.dto;

import tn.iit.gestionstages.domain.Person;

public record PersonSummary(Long id, String fullName) {

    public static PersonSummary from(Person person) {
        return person == null ? null : new PersonSummary(person.getId(), person.getFullName());
    }
}
