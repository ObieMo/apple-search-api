package com.obie.apple_search_api.apple.apps;

import java.util.List;

import com.obie.apple_search_api.client.apple.AppleSearchClient;
import org.springframework.stereotype.Service;

@Service
public class AppService {

    private final AppleSearchClient searchClient;

    public AppService(AppleSearchClient searchClient) {
        this.searchClient = searchClient;
    }

    public List<AppDto> search(String term, int limit) {
        return searchClient.search(term, limit, "software").results().stream()
                .map(AppDto::from)
                .toList();
    }
}
