package com.obie.apple_search_api.client.apple;

import com.obie.apple_search_api.client.apple.model.lookup.AppleMdmLookupResponse;
import com.obie.apple_search_api.client.apple.model.search.AppleSearchResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
public class AppleClient {

    private final RestClient searchClient;
    private final RestClient lookupClient;
    private final ObjectMapper objectMapper;

    public AppleClient(@Qualifier("appleSearchRestClient") RestClient searchClient,
            @Qualifier("appleMdmRestClient") RestClient lookupClient, ObjectMapper objectMapper) {
        this.searchClient = searchClient;
        this.lookupClient = lookupClient;
        this.objectMapper = objectMapper;
    }

    public AppleSearchResponse search(String term, int limit, String media) {
        byte[] response = searchClient.get()
                .uri("https://itunes.apple.com/search?term={term}&limit={limit}&media={media}", term, limit, media)
                .retrieve()
                .body(byte[].class);
        // Apple can serve JSON with a JavaScript content type.
        AppleSearchResponse search = response == null ? null : objectMapper.readValue(response, AppleSearchResponse.class);
        if (search == null || search.results() == null) {
            throw new InvalidAppleResponseException("Apple search response is missing the results list");
        }
        return search;
    }

    public AppleMdmLookupResponse lookup(long id, String countryCode, String language) {
        return lookupClient.get()
                .uri("https://uclient-api.itunes.apple.com/WebObjects/MZStorePlatform.woa/wa/lookup?version=2&id={id}"
                        + "&p=mdm-lockup&caller=MDM&platform=enterprisestore&cc={countryCode}&l={language}",
                        id, countryCode, language)
                .retrieve()
                .requiredBody(AppleMdmLookupResponse.class);
    }
}
