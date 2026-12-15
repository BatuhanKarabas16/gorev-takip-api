package com.gorevtakip.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Uygulamanın herhangi bir yerinde fırlatılan hataları yakalar ve
 * anlamlı bir HTTP durum kodu + JSON gövdesine çevirir.
 * Böylece her controller metodunda try/catch yazmamız gerekmez.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Görev bulunamadı → 404 Not Found */
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TaskNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    /** @Valid doğrulaması başarısız → 400 Bad Request, hangi alanın neden hatalı olduğu ile */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Gönderilen veri geçersiz", request, fieldErrors);
    }

    /** Bozuk JSON, yanlış enum değeri ("status": "BITTI"), yanlış tarih biçimi → 400 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST,
                "İstek gövdesi okunamadı. JSON biçimini, durum/öncelik değerlerini ve tarih biçimini (yyyy-MM-dd) kontrol edin.",
                request, null);
    }

    /** Yanlış tipte yol/sorgu parametresi (/api/tasks/abc, ?status=BITTI) → 400 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = "'" + ex.getName() + "' parametresi için geçersiz değer: " + ex.getValue();
        return build(HttpStatus.BAD_REQUEST, message, request, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                HttpServletRequest request, Map<String, String> fieldErrors) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                fieldErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}
