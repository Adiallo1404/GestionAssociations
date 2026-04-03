package gestionAssociations.exception;

import java.text.MessageFormat;

public class ResourceAlreadyExistException extends RuntimeException {


    private static final long serialVersionUID = 1L;

    public ResourceAlreadyExistException(String message) {
        super(message);
    }

    public ResourceAlreadyExistException(String pattern, Object ... arguments) {
        super(MessageFormat.format(pattern, arguments));
    }
}
