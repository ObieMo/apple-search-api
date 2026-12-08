package com.obie.apple_search_api.apple.apps;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.obie.apple_search_api.client.apple.AppleClient;
import com.obie.apple_search_api.client.apple.model.lookup.AppleMdmLookupResponse;
import com.obie.apple_search_api.client.apple.model.search.AppleSearchResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = "app.security.enabled=false")
class AppServiceCacheTest {

    @Autowired private AppService service;
    @Autowired private AtomicLong clock;
    @Autowired private ObjectMapper mapper;
    @MockitoBean private AppleClient apple;

    @Test
    void emptySearchIsCachedForFiveMinutesFromWrite() {
        var empty = new AppleSearchResponse(0L, List.of(), Map.of());
        when(apple.search("pages", 5, "software")).thenReturn(empty);

        assertThat(service.search("pages", 5)).isEmpty();
        clock.addAndGet(Duration.ofMinutes(4).toNanos());
        assertThat(service.search("pages", 5)).isEmpty();
        verify(apple).search("pages", 5, "software");

        clock.addAndGet(Duration.ofMinutes(1).toNanos());
        assertThat(service.search("pages", 5)).isEmpty();
        verify(apple, times(2)).search("pages", 5, "software");
    }

    @Test
    void retriesMissingDetailsAndCachesFoundAppsByStoreAndLanguage() {
        var missing = new AppleMdmLookupResponse(null, null, Map.of(), null, Map.of());
        var found = mapper.readValue("""
                {"results":{"42":{"id":"42","name":"Pages"}}}
                """, AppleMdmLookupResponse.class);
        when(apple.lookup(42, "de", "de")).thenReturn(missing, found);
        when(apple.lookup(42, "de", "en")).thenReturn(missing);
        when(apple.lookup(42, "at", "de")).thenReturn(missing);

        assertThat(service.details(42, "de", "de")).isEmpty();
        assertThat(service.details(42, "de", "de")).isPresent();
        assertThat(service.details(42, "de", "de")).isPresent();
        verify(apple, times(2)).lookup(42, "de", "de");

        assertThat(service.details(42, "de", "en")).isEmpty();
        assertThat(service.details(42, "at", "de")).isEmpty();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class CacheClockConfiguration {
        @Bean
        AtomicLong clock() {
            return new AtomicLong();
        }

        @Bean
        CacheManagerCustomizer<CaffeineCacheManager> useTestClock(
                @Value("${spring.cache.caffeine.spec}") String spec, AtomicLong clock) {
            return manager -> manager.setCaffeine(Caffeine.from(spec).ticker(clock::get));
        }
    }
}
