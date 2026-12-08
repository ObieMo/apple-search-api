package com.obie.apple_search_api.client.apple.model.search;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import tools.jackson.databind.JsonNode;

public record AppleSearchResult(
        List<String> advisories,
        List<String> appletvScreenshotUrls,
        Long artistId,
        String artistName,
        String artistViewUrl,
        String artworkUrl100,
        String artworkUrl512,
        String artworkUrl60,
        Double averageUserRating,
        Double averageUserRatingForCurrentVersion,
        String bundleId,
        String contentAdvisoryRating,
        String currency,
        String currentVersionReleaseDate,
        String description,
        List<String> features,
        String fileSizeBytes,
        String formattedPrice,
        List<String> genreIds,
        List<String> genres,
        List<String> ipadScreenshotUrls,
        Boolean isGameCenterEnabled,
        Boolean isVppDeviceBasedLicensingEnabled,
        String kind,
        List<String> languageCodesISO2A,
        String minimumOsVersion,
        BigDecimal price,
        Long primaryGenreId,
        String primaryGenreName,
        String releaseDate,
        String releaseNotes,
        List<String> screenshotUrls,
        String sellerName,
        String sellerUrl,
        List<String> supportedDevices,
        String trackCensoredName,
        String trackContentRating,
        Long trackId,
        String trackName,
        String trackViewUrl,
        Long userRatingCount,
        Long userRatingCountForCurrentVersion,
        String version,
        String wrapperType,
        @JsonAnySetter Map<String, JsonNode> additionalProperties) {
}
