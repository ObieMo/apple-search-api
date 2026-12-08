package com.obie.apple_search_api.shared.error;

import java.util.List;

import com.obie.apple_search_api.apple.apps.AppNotFoundException;
import com.obie.apple_search_api.client.apple.InvalidAppleResponseException;
import com.obie.apple_search_api.shared.error.ApiError.FieldIssue;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (ex.isForReturnValue()) {
            return internalError(ex, request);
        }
        var issues = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error ->
                        new FieldIssue(result.getMethodParameter().getParameterName(), error.getDefaultMessage())))
                .toList();
        return validationError(request, issues);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return invalidField(request, ex.getParameterName(), "is required");
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (ex instanceof MethodArgumentTypeMismatchException argument) {
            Class<?> type = argument.getRequiredType();
            if ("id".equals(argument.getName()) && type == long.class) {
                return invalidField(request, "id", "Id should be a number");
            }
            String message = type == int.class || type == long.class ? "must be a whole number" : "has an invalid value";
            return invalidField(request, argument.getName(), message);
        }
        return super.handleTypeMismatch(ex, headers, status, request);
    }

    private ResponseEntity<Object> invalidField(WebRequest request, String field, String message) {
        return validationError(request, List.of(new FieldIssue(field, message)));
    }

    private ResponseEntity<Object> validationError(WebRequest request, List<FieldIssue> issues) {
        log.debug("400 Bad Request for {}: {}", request.getDescription(false), issues);
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR", "Check the highlighted fields.", issues));
    }

    @ExceptionHandler(AppNotFoundException.class)
    public ResponseEntity<ApiError> appNotFound(AppNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError("APP_NOT_FOUND", "No app was found for this ID."));
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        return super.createResponseEntity(new ApiError(httpStatus.name(), httpStatus.getReasonPhrase()),
                headers, status, request);
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ApiError> appleUnavailable(CallNotPermittedException ex) {
        log.debug("Apple circuit breaker rejected request: {}", ex.getCausingCircuitBreakerName());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiError("APPLE_UNAVAILABLE", "Apple is temporarily unavailable. Please try again later."));
    }

    @ExceptionHandler(InvalidAppleResponseException.class)
    public ResponseEntity<ApiError> invalidAppleResponse(InvalidAppleResponseException ex, WebRequest request) {
        log.warn("502 Bad Gateway for {}: {}", request.getDescription(false), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ApiError("INVALID_APPLE_RESPONSE", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> internalError(Exception ex, WebRequest request) {
        log.error("500 Internal Server Error for {}", request.getDescription(false), ex);
        return ResponseEntity.internalServerError().body(new ApiError("INTERNAL_SERVER_ERROR", "Internal server error"));
    }
}
