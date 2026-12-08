package com.obie.apple_search_api.apple.apps;

import java.util.List;
import java.util.Optional;

import com.obie.apple_search_api.client.apple.AppleMdmLookupClient;
import com.obie.apple_search_api.client.apple.AppleSearchClient;
import org.springframework.stereotype.Service;

@Service
public class AppService {

    private final AppleSearchClient searchClient;
    private final AppleMdmLookupClient lookupClient;

    public AppService(AppleSearchClient searchClient, AppleMdmLookupClient lookupClient) {
        this.searchClient = searchClient;
        this.lookupClient = lookupClient;
    }

    public List<AppDto> search(String term, int limit) {
        return searchClient.search(term, limit, "software").results().stream()
                .map(AppDto::from)
                .toList();
    }

    public Optional<AppDetailsDto> details(long id, String countryCode, String language) {
        var results = lookupClient.lookup(id, countryCode, language).results();
        return Optional.ofNullable(results.get(Long.toString(id))).map(AppDetailsDto::from);
    }
}
