package pe.gob.mincetur.informetecnico.infrastructure.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import pe.gob.mincetur.informetecnico.application.dto.ErrorResponse;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones para los controladores REST.
 * Proporciona respuestas de error consistentes.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja errores de validación de entrada.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {

        String errores = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));

        log.error("Error de validación: {}", errores);

        ErrorResponse error = ErrorResponse.builder()
            .mensaje("Error de validación: " + errores)
            .codigo("VALIDATION_ERROR")
            .timestamp(LocalDateTime.now().toString())
            .path(request.getDescription(false))
            .build();

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Maneja errores de argumento ilegal.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {

        log.error("Argumento ilegal: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.builder()
            .mensaje(ex.getMessage())
            .codigo("INVALID_ARGUMENT")
            .timestamp(LocalDateTime.now().toString())
            .path(request.getDescription(false))
            .build();

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Maneja errores de tamaño de archivo excedido.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeException(
            MaxUploadSizeExceededException ex, WebRequest request) {

        log.error("Tamaño de archivo excedido: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.builder()
            .mensaje("El tamaño del archivo excede el límite permitido")
            .codigo("FILE_SIZE_EXCEEDED")
            .timestamp(LocalDateTime.now().toString())
            .path(request.getDescription(false))
            .build();

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(error);
    }

    /**
     * Maneja errores generales de runtime.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, WebRequest request) {

        log.error("Error de runtime: {}", ex.getMessage(), ex);

        ErrorResponse error = ErrorResponse.builder()
            .mensaje("Error interno del servidor: " + ex.getMessage())
            .codigo("INTERNAL_ERROR")
            .timestamp(LocalDateTime.now().toString())
            .path(request.getDescription(false))
            .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Maneja cualquier otro tipo de excepción no capturada.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {

        log.error("Error no esperado: {}", ex.getMessage(), ex);

        ErrorResponse error = ErrorResponse.builder()
            .mensaje("Error inesperado del servidor")
            .codigo("UNEXPECTED_ERROR")
            .timestamp(LocalDateTime.now().toString())
            .path(request.getDescription(false))
            .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
