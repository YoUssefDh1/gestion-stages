package tn.iit.gestionstages.service.command;

import tn.iit.gestionstages.domain.ObservationType;

public record ObservationCommand(ObservationType type, String content) {
}
