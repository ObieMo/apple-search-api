package com.obie.apple_search_api.shared.error;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    record FieldIssue(String field, String message) {}
    record ValidationError(List<FieldIssue> errors) {}
    record ServerError(String message) {}

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (ex.isForReturnValue()) {
            return internalError(ex);
        }
        var issues = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error ->
                        new FieldIssue(result.getMethodParameter().getParameterName(), error.getDefaultMessage())))
                .toList();
        return ResponseEntity.badRequest().body(new ValidationError(issues));
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return invalidField(ex.getParameterName(), "is required");
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (ex instanceof MethodArgumentTypeMismatchException argument) {
            Class<?> type = argument.getRequiredType();
            if ("id".equals(argument.getName()) && type == long.class) {
                return invalidField("id", "Id should be a number");
            }
            String message = type == int.class || type == long.class ? "must be a whole number" : "has an invalid value";
            return invalidField(argument.getName(), message);
        }
        return super.handleTypeMismatch(ex, headers, status, request);
    }

    private ResponseEntity<Object> invalidField(String field, String message) {
        return ResponseEntity.badRequest().body(new ValidationError(List.of(new FieldIssue(field, message))));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> internalError(Exception ex) {
        log.error("Unexpected error while handling API request", ex);
        return ResponseEntity.internalServerError().body(new ServerError("Internal server error"));
    }
}
