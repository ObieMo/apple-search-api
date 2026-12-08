package com.obie.apple_search_api;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.support.HttpRequestWrapper;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "apple.client.search.read-timeout=200ms",
        "apple.client.mdm-lookup.read-timeout=200ms"
})
@WithMockUser(username = "admin", roles = "ADMIN")
@AutoConfigureMockMvc
class AppApiTimeoutTest {

    private static HttpServer appleServer;

    @Autowired
    private MockMvc api;

    @BeforeAll
    static void startSlowAppleServer() throws IOException {
        appleServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        appleServer.createContext("/", exchange -> {
            try (exchange) {
                Thread.sleep(1000);
                String results = exchange.getRequestURI().getPath().equals("/search") ? "[]" : "{}";
                byte[] body = ("{\"results\":" + results + "}").getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
        appleServer.start();
    }

    @AfterAll
    static void stopAppleServer() {
        appleServer.stop(0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/apps/search?term=pages", "/api/apps/details?id=361309726"})
    void returnsServerErrorWhenAppleTimesOut(String path) throws Exception {
        var result = api.perform(get(path))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andReturn();

        assertThat(result.getResolvedException()).hasRootCauseInstanceOf(HttpTimeoutException.class);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class LocalAppleConfiguration {
        @Bean
        RestClientCustomizer redirectAppleRequests() {
            return builder -> builder.requestInterceptor((request, body, execution) ->
                    execution.execute(new HttpRequestWrapper(request) {
                        @Override
                        public URI getURI() {
                            URI original = super.getURI();
                            return URI.create("http://127.0.0.1:" + appleServer.getAddress().getPort()
                                    + original.getRawPath() + "?" + original.getRawQuery());
                        }
                    }, body));
        }
    }
}
