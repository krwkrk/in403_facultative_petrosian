package ua.com.reactive.in403_facultative_petrosian.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ErrorHandlingAdvice {

    @ExceptionHandler({DataIntegrityViolationException.class, io.r2dbc.spi.R2dbcDataIntegrityViolationException.class})
    public ResponseEntity<Map<String, String>> dataIntegrity(Exception exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Операцію порушує цілісність даних"));
    }
}
