package com.obie.apple_search_api.apple.apps;

import java.math.BigDecimal;
import java.util.List;

import com.obie.apple_search_api.client.apple.model.lookup.AppleMdmLookupResult;
import tools.jackson.databind.JsonNode;

public record AppDetailsDto(Long id, String name, String iconUrl, String bundleId, String version,
        BigDecimal price, String formattedPrice, List<String> supportedPlatforms, String description, String whatsNew) {

    public static AppDetailsDto from(AppleMdmLookupResult result) {
        JsonNode offer = result.offers() == null || result.offers().isEmpty() ? null : result.offers().getFirst();
        JsonNode price = offer == null ? null : offer.path("price");
        String iconUrl = result.artwork() == null ? null : result.artwork().path("url").stringValue();
        return new AppDetailsDto(Long.valueOf(result.id()), result.name(), iconUrl, result.bundleId(),
                offer == null ? null : offer.path("version").path("display").stringValue(),
                price != null && price.isNumber() ? price.decimalValue() : null,
                offer == null ? null : offer.path("priceFormatted").stringValue(), result.deviceFamilies(),
                result.description() == null ? null : result.description().path("standard").stringValue(),
                result.whatsNew());
    }
}
