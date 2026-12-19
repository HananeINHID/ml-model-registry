
package ma.inpt.mlregistry.exception;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Erreur 404 : ressource introuvable
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            ResourceNotFoundException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Not Found");
        error.put("code", "RESOURCE_NOT_FOUND");
        error.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Erreur 400 : validation des champs du DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, Object> error = new HashMap<>();
        Map<String, String> details = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
            details.put(fieldError.getField(), fieldError.getDefaultMessage())
        );

        error.put("error", "Validation Failed");
        error.put("code", "BODY_NOT_VALID");
        error.put("details", details);

        return ResponseEntity.badRequest().body(error);
    }

    // Erreur 400 : paramètres invalides
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolation(
            ConstraintViolationException ex) {

        boolean parameterViolation = ex.getConstraintViolations().stream().anyMatch(violation -> {
            for (var node : violation.getPropertyPath()) {
                if (node.getKind() == ElementKind.PARAMETER || node.getKind() == ElementKind.CROSS_PARAMETER) {
                    return true;
                }
            }
            return false;
        });
        if (!parameterViolation) {
            return handleGeneralException(ex);
        }

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid Parameter");
        error.put("code", "PARAMS_NOT_VALID");
        error.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(error);
    }

    // Erreur 400 : JSON invalide
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid JSON");
        error.put("code", "BODY_NOT_VALID");
        error.put("message", "The request body is invalid or malformed.");

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ResourceConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Conflict", "code", ex.getCode(), "message", ex.getMessage()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, String>> handleMethodValidation(HandlerMethodValidationException ex) {
        if (ex.isForReturnValue()) {
            return handleGeneralException(ex);
        }
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Invalid Parameter", "code", "PARAMS_NOT_VALID",
                "message", "A request parameter is invalid."));
    }

    // Erreur 400 : paramètre de requête absent ou impossible à convertir
    @ExceptionHandler({TypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> handleInvalidRequestParameter(
            Exception ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid Parameter");
        error.put("code", "PARAMS_NOT_VALID");
        if (ex instanceof MissingServletRequestParameterException missing) {
            error.put("message", "Required request parameter '" + missing.getParameterName() + "' is missing.");
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            error.put("message", "Request parameter '" + mismatch.getName() + "' has an invalid value.");
        } else {
            error.put("message", "A request parameter has an invalid value.");
        }

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<Map<String, String>> handlePathNotFound(Exception ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "error", "Not Found", "code", "PATH_NOT_FOUND", "message", "Route not found."));
    }

    // Conserve notamment le statut 405 et les en-têtes HTTP associés.
    @ExceptionHandler({
        HttpRequestMethodNotSupportedException.class
    })
    public ResponseEntity<Map<String, String>> handleSpringHttpError(
            Exception exception) {

        ErrorResponse ex = (ErrorResponse) exception;

        Map<String, String> error = new HashMap<>();
        String title = ex.getBody().getTitle();
        String detail = ex.getBody().getDetail();
        error.put("error", title == null || title.isBlank()
                ? ex.getStatusCode().toString()
                : title);
        error.put("message", detail == null || detail.isBlank()
                ? "The request could not be completed."
                : detail);

        return ResponseEntity.status(ex.getStatusCode())
                .headers(ex.getHeaders())
                .body(error);
    }

    // Erreur 500 : erreur interne du serveur
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(
            Exception ex) {

        LOGGER.error("Unexpected server error", ex);

        Map<String, String> error = new HashMap<>();
        error.put("error", "Internal Server Error");
        error.put("code", "SERVER_ERROR");
        error.put("message", "An unexpected error occurred.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
