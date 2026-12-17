package gestionAssociations.controllers;

import gestionAssociations.exception.AiActionConflictException;
import gestionAssociations.exception.ExchangeRateNotFoundException;
import gestionAssociations.exception.ForbiddenActionException;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler({
            ResourceAlreadyExistException.class,
            AiActionConflictException.class
    })
    public ApiError alreadyExist(Exception e) {

        log.warn("Resource conflict: {}", e.getMessage());

        return new ApiError(
                HttpStatus.CONFLICT.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({
            ResourceNotFoundException.class,
            ExchangeRateNotFoundException.class
    })
    public ApiError notFound(Exception e) {

        log.warn("Resource not found: {}", e.getMessage());

        return new ApiError(
                HttpStatus.NOT_FOUND.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiError badRequest(IllegalArgumentException e) {

        log.warn("Invalid request: {}", e.getMessage());

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                e.getMessage()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiError invalidRequestBody(
            HttpMessageNotReadableException e) {

        log.warn("Malformed request body");

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid or malformed request body."
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiError invalidParameter(
            MethodArgumentTypeMismatchException e) {

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid value for parameter: " + e.getName()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ApiError missingParameter(
            MissingServletRequestParameterException e) {

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Missing required parameter: " + e.getParameterName()
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiError validationFailed(
            MethodArgumentNotValidException e) {

        List<String> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": "
                                + error.getDefaultMessage())
                .toList();

        log.warn("Request body validation failed");

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors
        );
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiError constraintViolation(
            ConstraintViolationException e) {

        List<String> errors = e.getConstraintViolations()
                .stream()
                .map(violation ->
                        violation.getPropertyPath() + ": "
                                + violation.getMessage())
                .toList();

        return new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Constraint validation failed",
                errors
        );
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public org.springframework.http.ResponseEntity<ApiError>
    methodValidationFailed(HandlerMethodValidationException e) {

        if (e.isForReturnValue()) {

            log.error("Controller return value validation failed");

            return org.springframework.http.ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiError(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "An unexpected server error occurred."
                    ));
        }

        return org.springframework.http.ResponseEntity
                .badRequest()
                .body(new ApiError(
                        HttpStatus.BAD_REQUEST.value(),
                        "Request parameter validation failed."
                ));
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({
            ForbiddenActionException.class,
            AccessDeniedException.class
    })
    public ApiError forbiddenAction(Exception e) {

        log.warn("Access denied");

        return new ApiError(
                HttpStatus.FORBIDDEN.value(),
                "Access denied."
        );
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(AuthenticationException.class)
    public ApiError unauthorized(AuthenticationException e) {

        log.warn("Authentication failed");

        return new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "Authentication is required or credentials are invalid."
        );
    }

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

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(TransientAiException.class)
    public ApiError aiServiceUnavailable(TransientAiException e) {

        log.warn(
                "AI service temporarily unavailable - exceptionType: {}",
                e.getClass().getSimpleName()
        );

        return new ApiError(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "The AI service is temporarily unavailable. "
                        + "Please try again later."
        );
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ApiError internalError(Exception e) {

        log.error("Unexpected server error", e);

        return new ApiError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected server error occurred."
        );
    }

    @Data
    @AllArgsConstructor
    public static class ApiError {

        private Integer code;
        private String message;
        private List<String> errors;

        public ApiError(Integer code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}