package com.obie.apple_search_api.client.apple.model.lookup;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import tools.jackson.databind.JsonNode;

public record AppleMdmLookupResult(
        String artistId,
        String artistName,
        String artistUrl,
        JsonNode artwork,
        String bundleId,
        JsonNode contentRatingsBySystem,
        String copyright,
        JsonNode description,
        List<String> deviceFamilies,
        JsonNode editorialArtwork,
        List<String> genreNames,
        List<JsonNode> genres,
        Boolean hasInAppPurchases,
        Boolean hasPrimaryArtist,
        JsonNode iconArtwork,
        String id,
        Boolean isVppDeviceBasedLicensingEnabled,
        JsonNode itunesNotes,
        String kind,
        String latestVersionReleaseDate,
        String minimumOSVersion,
        String name,
        String nameRaw,
        String nameSortValue,
        List<JsonNode> offers,
        String releaseDate,
        String requiredCapabilities,
        String shortUrl,
        JsonNode softwareInfo,
        String subtitle,
        JsonNode templatizedArtwork,
        String url,
        JsonNode userRating,
        String whatsNew,
        @JsonAnySetter Map<String, JsonNode> additionalProperties) {
}
