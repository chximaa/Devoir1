package com.example.demo;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ErrorHandler {
    private ResponseEntity<Map<String, String>> error(int status, String code) {
        return ResponseEntity.status(status).body(Map.of("error", code));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HandlerMethodValidationException.class})
    ResponseEntity<?> params(Exception e) { return error(400, "PARAMS_NOT_VALID"); }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<?> body(Exception e) { return error(400, "BODY_NOT_VALID"); }

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<?> notFound() { return error(404, "RESOURCE_NOT_FOUND"); }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<?> path() { return error(404, "PATH_NOT_FOUND"); }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<?> method() { return error(405, "METHOD_NOT_ALLOWED"); }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> conflict(ResponseStatusException e) {
        return error(e.getStatusCode().value(), "BODY_NOT_VALID");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> server(Exception e) { return error(500, "SERVER_ERROR"); }
}
