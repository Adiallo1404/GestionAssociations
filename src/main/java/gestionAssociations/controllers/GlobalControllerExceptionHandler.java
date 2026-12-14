package gestionAssociations.controllers;

import gestionAssociations.exception.ForbiddenActionException;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler({ResourceAlreadyExistException.class,
            gestionAssociations.exception.AiActionConflictException.class})
    public ApiError alreadyExist(Exception e) {
        log.error(e.getMessage());
        return new ApiError(
                HttpStatus.CONFLICT.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ApiError notFound(Exception e) {
        log.error(e.getMessage());
        return new ApiError(
                HttpStatus.NOT_FOUND.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class
    })
    public ApiError badRequest(Exception e) {
        log.error(e.getMessage());
        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiError invalidParameter(
            MethodArgumentTypeMismatchException e) {

        log.warn("Invalid request parameter: {}", e.getName());

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid value for parameter: " + e.getName()
        );
    }

    // Triggered by @Valid validation failures on request bodies.
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiError validationFailed(
            MethodArgumentNotValidException e) {

        List<String> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": " + error.getDefaultMessage())
                .toList();

        log.error("Validation failed: {}", errors);

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors
        );
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({
            ForbiddenActionException.class,
            AccessDeniedException.class
    })
    public ApiError forbiddenAction(Exception e) {
        log.error(e.getMessage());
        return new ApiError(
                HttpStatus.FORBIDDEN.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({
            BadCredentialsException.class,
            UsernameNotFoundException.class
    })
    public ApiError unauthorized(Exception e) {
        log.error(e.getMessage());
        return new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "Invalid email or password"
        );
    }

    // Handle non-retryable AI provider failures.
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    @ExceptionHandler(NonTransientAiException.class)
    public ApiError aiProviderError(NonTransientAiException e) {

        log.error(
                "AI provider request failed - exceptionType: {}",
                e.getClass().getSimpleName()
        );

        return new ApiError(
                HttpStatus.BAD_GATEWAY.value(),
                "The AI provider could not process the request."
        );
    }

    // Handle temporary AI provider failures.
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(TransientAiException.class)
    public ApiError aiServiceUnavailable(TransientAiException e) {

        log.warn(
                "AI service temporarily unavailable - exceptionType: {}",
                e.getClass().getSimpleName()
        );

        return new ApiError(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "The AI service is temporarily unavailable. Please try again later."
        );
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ApiError internalError(Exception e) {
        log.error("internalError", e);
        return new ApiError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected server error occurred."
        );
    }

    @Data
    @AllArgsConstructor
    static class ApiError {

        private Integer code;
        private String message;
        private List<String> errors;

        public ApiError(Integer code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}