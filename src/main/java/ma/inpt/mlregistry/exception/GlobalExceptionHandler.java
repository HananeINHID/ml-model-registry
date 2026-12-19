
package ma.inpt.mlregistry.exception;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid Parameter");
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

    // Erreur 400 : argument invalide
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Bad Request");
        error.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(error);
    }

    // Erreur 400 : paramètre de requête absent ou impossible à convertir
    @ExceptionHandler({TypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> handleInvalidRequestParameter(
            Exception ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid Parameter");
        if (ex instanceof MissingServletRequestParameterException missing) {
            error.put("message", "Required request parameter '" + missing.getParameterName() + "' is missing.");
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            error.put("message", "Request parameter '" + mismatch.getName() + "' has an invalid value.");
        } else {
            error.put("message", "A request parameter has an invalid value.");
        }

        return ResponseEntity.badRequest().body(error);
    }

    // Exceptions Spring qui portent déjà leur statut HTTP (405, 404, etc.)
    @ExceptionHandler({
        HttpRequestMethodNotSupportedException.class,
        NoHandlerFoundException.class,
        NoResourceFoundException.class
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

        Map<String, String> error = new HashMap<>();
        error.put("error", "Internal Server Error");
        error.put("message", "An unexpected error occurred.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
