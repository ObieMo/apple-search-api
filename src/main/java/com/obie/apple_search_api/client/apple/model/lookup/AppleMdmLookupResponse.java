package com.obie.apple_search_api.client.apple.model.lookup;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import tools.jackson.databind.JsonNode;

public record AppleMdmLookupResponse(
        Boolean isAuthenticated,
        JsonNode meta,
        Map<String, AppleMdmLookupResult> results,
        Long version,
        @JsonAnySetter Map<String, JsonNode> additionalProperties) {
}
