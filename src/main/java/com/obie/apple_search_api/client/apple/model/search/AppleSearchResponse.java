package com.obie.apple_search_api.client.apple.model.search;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import tools.jackson.databind.JsonNode;

public record AppleSearchResponse(
        Long resultCount,
        List<AppleSearchResult> results,
        @JsonAnySetter Map<String, JsonNode> additionalProperties) {
}
