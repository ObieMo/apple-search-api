package com.obie.apple_search_api.apple.apps;

import com.obie.apple_search_api.client.apple.model.search.AppleSearchResult;

public record AppDto(Long id, String name, String iconUrl) {

    public static AppDto from(AppleSearchResult result) {
        return new AppDto(result.trackId(), result.trackName(), result.artworkUrl100());
    }
}
