package in.co.princesingh.athlyx.auth.exceptions;

import java.util.Map;

public class UserAlreadyExistsException extends RuntimeException {

    private final Map<String, String> errors;

    public UserAlreadyExistsException(Map<String, String> errors) {
        super("User already exists");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
