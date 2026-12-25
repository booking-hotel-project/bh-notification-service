/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.http.converter.HttpMessageNotReadableException
 *  org.springframework.web.bind.MethodArgumentNotValidException
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.RestControllerAdvice
 *  org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
 *  org.springframework.web.servlet.resource.NoResourceFoundException
 *  ru.booking.hotel.notification.api.dto.response.ApiErrorResponse
 *  ru.booking.hotel.notification.exception.NotificationConflictException
 *  ru.booking.hotel.notification.exception.NotificationExceptionHandler
 *  ru.booking.hotel.notification.exception.NotificationNotFoundException
 */
package ru.booking.hotel.notification.exception;

import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.booking.hotel.notification.api.dto.response.ApiErrorResponse;
import ru.booking.hotel.notification.exception.NotificationConflictException;
import ru.booking.hotel.notification.exception.NotificationNotFoundException;

@RestControllerAdvice
public class NotificationExceptionHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationExceptionHandler.class);

    @ExceptionHandler(value={NotificationNotFoundException.class})
    public ResponseEntity<ApiErrorResponse> handleNotFound(NotificationNotFoundException ex) {
        log.warn("\u041d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u043e: {}", ex.getMessage());
        return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body(new ApiErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(value={NotificationConflictException.class})
    public ResponseEntity<ApiErrorResponse> handleConflict(NotificationConflictException ex) {
        log.warn("\u041a\u043e\u043d\u0444\u043b\u0438\u043a\u0442: {}", ex.getMessage());
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CONFLICT).body(new ApiErrorResponse("CONFLICT", ex.getMessage()));
    }

    @ExceptionHandler(value={NoResourceFoundException.class})
    public ResponseEntity<ApiErrorResponse> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body(new ApiErrorResponse("NOT_FOUND", "\u0420\u0435\u0441\u0443\u0440\u0441 \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d"));
    }

    @ExceptionHandler(value={HttpMessageNotReadableException.class})
    public ResponseEntity<ApiErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        log.warn("\u041d\u0435\u043a\u043e\u0440\u0440\u0435\u043a\u0442\u043d\u043e\u0435 \u0442\u0435\u043b\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0430: {}", ex.getMessage());
        return ResponseEntity.status((HttpStatusCode)HttpStatus.BAD_REQUEST).body(new ApiErrorResponse("VALIDATION_FAILED", "\u041d\u0435\u043a\u043e\u0440\u0440\u0435\u043a\u0442\u043d\u043e\u0435 \u0442\u0435\u043b\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0430"));
    }

    @ExceptionHandler(value={MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("\u041d\u0435\u043a\u043e\u0440\u0440\u0435\u043a\u0442\u043d\u044b\u0439 \u043f\u0430\u0440\u0430\u043c\u0435\u0442\u0440 {}: {}", ex.getName(), ex.getMessage());
        return ResponseEntity.status((HttpStatusCode)HttpStatus.BAD_REQUEST).body(new ApiErrorResponse("VALIDATION_FAILED", "\u041d\u0435\u043a\u043e\u0440\u0440\u0435\u043a\u0442\u043d\u044b\u0439 \u043f\u0430\u0440\u0430\u043c\u0435\u0442\u0440 " + ex.getName()));
    }

    @ExceptionHandler(value={MethodArgumentNotValidException.class})
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining("; "));
        log.warn("\u041e\u0448\u0438\u0431\u043a\u0430 \u0432\u0430\u043b\u0438\u0434\u0430\u0446\u0438\u0438: {}", message);
        return ResponseEntity.status((HttpStatusCode)HttpStatus.BAD_REQUEST).body(new ApiErrorResponse("VALIDATION_FAILED", message));
    }

    @ExceptionHandler(value={Exception.class})
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex) {
        log.error("\u041d\u0435\u043f\u0440\u0435\u0434\u0432\u0438\u0434\u0435\u043d\u043d\u0430\u044f \u043e\u0448\u0438\u0431\u043a\u0430", (Throwable)ex);
        return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiErrorResponse("INTERNAL_ERROR", "\u0412\u043d\u0443\u0442\u0440\u0435\u043d\u043d\u044f\u044f \u043e\u0448\u0438\u0431\u043a\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0430"));
    }
}


