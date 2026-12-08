package com.obie.apple_search_api.client.apple;

import com.obie.apple_search_api.client.apple.model.lookup.AppleMdmLookupResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AppleMdmLookupClient {

    private final RestClient client;

    public AppleMdmLookupClient(@Qualifier("appleMdmRestClient") RestClient client) {
        this.client = client;
    }

    public AppleMdmLookupResponse lookup(long id, String countryCode, String language) {
        return client.get()
                .uri("https://uclient-api.itunes.apple.com/WebObjects/MZStorePlatform.woa/wa/lookup?version=2&id={id}"
                        + "&p=mdm-lockup&caller=MDM&platform=enterprisestore&cc={countryCode}&l={language}",
                        id, countryCode, language)
                .retrieve()
                .requiredBody(AppleMdmLookupResponse.class);
    }
}
