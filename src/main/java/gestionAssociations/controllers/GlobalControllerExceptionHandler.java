package gestionAssociations.controllers;

import gestionAssociations.exception.ForbiddenActionException;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(ResourceAlreadyExistException.class)
    public Error alreadyExist(Exception e) {
        log.error(e.getMessage());
        return new Error(HttpStatus.CONFLICT.value(), e.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(ResourceNotFoundException.class)
    public Error notFound(Exception e) {
        log.error(e.getMessage());
        return new Error(HttpStatus.NOT_FOUND.value(), e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public Error badRequest(Exception e) {
        log.error(e.getMessage());
        return new Error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(ForbiddenActionException.class)
    public Error forbiddenAction(Exception e) {
        log.error(e.getMessage());
        return new Error(HttpStatus.FORBIDDEN.value(), e.getMessage());
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public Error unauthorized(Exception e) {
        log.error(e.getMessage());
        return new Error(HttpStatus.UNAUTHORIZED.value(), "Email ou mot de passe incorrect");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Error internalError(Exception e) {
        log.error("internalError", e);
        return new Error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "An unexpected server error occurred.");
    }

    @Data
    @AllArgsConstructor
    static class Error {
        private Integer code;
        private String message;
        private List<String> errors;
        public Error(Integer code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
