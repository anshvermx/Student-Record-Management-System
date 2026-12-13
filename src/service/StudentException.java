package service;

/** Anything that goes wrong in the service layer, with a message safe to show the user. */
public class StudentException extends Exception {

    private static final long serialVersionUID = 1L;

    public StudentException(String message) {
        super(message);
    }

    public StudentException(String message, Throwable cause) {
        super(message, cause);
    }
}
