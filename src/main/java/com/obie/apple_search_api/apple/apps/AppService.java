package com.obie.apple_search_api.apple.apps;

import java.util.List;
import java.util.Optional;

import com.obie.apple_search_api.client.apple.AppleClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class AppService {

    private final AppleClient appleClient;

    public AppService(AppleClient appleClient) {
        this.appleClient = appleClient;
    }

    @Cacheable("appSearch")
    public List<AppDto> search(String term, int limit) {
        return appleClient.search(term, limit, "software").results().stream()
                .map(AppDto::from)
                .toList();
    }

    @Cacheable(value = "appDetails", unless = "#result == null")
    public Optional<AppDetailsDto> details(long id, String countryCode, String language) {
        var results = appleClient.lookup(id, countryCode, language).results();
        return Optional.ofNullable(results.get(Long.toString(id))).map(AppDetailsDto::from);
    }
}
