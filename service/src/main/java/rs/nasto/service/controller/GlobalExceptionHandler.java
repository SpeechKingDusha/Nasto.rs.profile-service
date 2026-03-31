package rs.nasto.service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import rs.nasto.profile_service.model.ErrorResponse;
import rs.nasto.profile_service.model.ValidationError;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Обработка ошибок валидации (например, @Pattern или @NotNull в DTO)
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(WebExchangeBindException ex) {
        List<ValidationError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> {
                    ValidationError ve = new ValidationError();
                    ve.setField(err.getField());
                    ve.setMessage(err.getDefaultMessage());
                    return ve;
                })
                .collect(Collectors.toList());

        ErrorResponse response = new ErrorResponse();
        response.setTimestamp(OffsetDateTime.now());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Validation failed");
        response.setErrors(errors);

        return ResponseEntity.badRequest().body(response);
    }

    // Обработка всех остальных исключений (бизнес-логика, БД)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {
        ErrorResponse response = new ErrorResponse();
        response.setTimestamp(OffsetDateTime.now());
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMessage(ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> handleServerWebInputException(ServerWebInputException ex) {
        String detailedMessage = ex.getReason();

        // Пытаемся достать корень проблемы из Jackson
        if (ex.getCause() instanceof com.fasterxml.jackson.databind.JsonMappingException jme) {
            detailedMessage = jme.getOriginalMessage();
        }

        ErrorResponse response = new ErrorResponse();
        response.setTimestamp(OffsetDateTime.now());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Malformed JSON: " + detailedMessage);

        // Печатаем в консоль, чтобы ты точно увидел ошибку
        ex.printStackTrace();

        return ResponseEntity.badRequest().body(response);
    }

}