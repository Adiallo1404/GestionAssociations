package gestionAssociations.exception;

import java.text.MessageFormat;

public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String pattern, Object ... arguments) {
        super(MessageFormat.format(pattern, arguments));
    }
}
