package tn.iit.gestionstages.exception;

/**
 * Thrown when a requested resource does not exist,
 * or exists but is not visible to the current user.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super(resourceName + " introuvable (id = " + id + ")");
    }
}
