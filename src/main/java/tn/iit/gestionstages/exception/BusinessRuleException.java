package tn.iit.gestionstages.exception;

/**
 * Thrown when an operation would break a business rule
 * (duplicate email, student already has an internship, illegal state transition...).
 * The message is user-facing and written in French.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
