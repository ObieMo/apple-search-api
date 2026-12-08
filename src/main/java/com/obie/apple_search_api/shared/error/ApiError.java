package com.obie.apple_search_api.shared.error;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

public record ApiError(String code, String message,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) List<FieldIssue> errors) {

    public ApiError(String code, String message) {
        this(code, message, List.of());
    }

    public record FieldIssue(String field, String message) {}
}
