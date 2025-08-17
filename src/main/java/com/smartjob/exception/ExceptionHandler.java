package com.smartjob.exception;

import com.smartjob.dto.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExceptionHandler {

    private static final String EXCEPTION_MESSAGE_CAUSE = "Exception Message {} Caused By {}";

    Logger logger = LoggerFactory.getLogger(ExceptionHandler.class);

    @org.springframework.web.bind.annotation.ExceptionHandler({HttpRequestMethodNotSupportedException.class})
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> httpRequestMethodNotSupportedExceptionHandler(
            HttpRequestMethodNotSupportedException e
    ) {
        logger.info(EXCEPTION_MESSAGE_CAUSE, e.getMessage(), e.getCause());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder().dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .title("Bad Request")
                        .detail(e.getMessage())
                        .build());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();

        // Errores de campos (e.g. @Size, @NotEmpty)
        errors.addAll(
                ex.getBindingResult().getFieldErrors()
                        .stream()
                        .map(error -> error.getField() + ": " + error.getDefaultMessage())
                        .collect(Collectors.toList())
        );

        // Errores de objeto completo (e.g. tus validaciones personalizadas con ConstraintValidator)
        errors.addAll(
                ex.getBindingResult().getGlobalErrors()
                        .stream()
                        .map(error -> error.getObjectName() + ": " + error.getDefaultMessage())
                        .collect(Collectors.toList())
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .title("Bad request")
                        .detail("Invalid input data: " + errors)
                        .build());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                .collect(Collectors.toList());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .title("Bad request")
                        .detail("Constraint violation " + errors)
                        .build());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler({ValidationException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationAndIllegalArgument(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .title("Bad request")
                        .detail(ex.getMessage()) // Mensaje claro
                        .build());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler({Exception.class, SocketException.class})
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> globalExceptionHandler(Exception e) {
        logger.info(EXCEPTION_MESSAGE_CAUSE, e.getMessage(), e.getCause());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder().dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                        .title("General Error")
                        .detail(e.getMessage() + " -> CAUSE: " + e.getCause() + " COMPLETE E >>> " + e)
                        .build());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler({PasswordException.class, EmailException.class})
    public ResponseEntity<ErrorResponse> contentGroupContentException(Exception e) {
        logger.info(EXCEPTION_MESSAGE_CAUSE, e.getMessage(), e.getCause());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder().dateTime(LocalDateTime.now())
                        .statusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .title("Bad request")
                        .detail("Message: " + e.getMessage())
                        .build());

    }
}
