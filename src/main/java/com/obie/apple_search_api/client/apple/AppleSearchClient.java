package com.obie.apple_search_api.client.apple;

import com.obie.apple_search_api.client.apple.model.search.AppleSearchResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
public class AppleSearchClient {

    private final RestClient client;
    private final ObjectMapper objectMapper;

    public AppleSearchClient(@Qualifier("appleSearchRestClient") RestClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    public AppleSearchResponse search(String term, int limit, String media) {
        byte[] response = client.get()
                .uri("https://itunes.apple.com/search?term={term}&limit={limit}&media={media}", term, limit, media)
                .retrieve()
                .requiredBody(byte[].class);
        // Apple can serve JSON with a JavaScript content type.
        return objectMapper.readValue(response, AppleSearchResponse.class);
    }
}
