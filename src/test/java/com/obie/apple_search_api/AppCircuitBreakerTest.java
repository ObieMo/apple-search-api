package com.obie.apple_search_api;

import java.net.http.HttpTimeoutException;

import com.obie.apple_search_api.apple.apps.AppController;
import com.obie.apple_search_api.apple.apps.AppService;
import com.obie.apple_search_api.client.apple.AppleClient;
import com.obie.apple_search_api.shared.error.ApiExceptionHandler;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AppCircuitBreakerTest {

    @ParameterizedTest
    @ValueSource(strings = {"/api/apps/search?term=pages", "/api/apps/details?id=361309726"})
    void sixthRequestIsRejectedWithoutCallingAppleAfterFiveTimeouts(String path) throws Exception {
        var builder = RestClient.builder();
        var apple = MockRestServiceServer.bindTo(builder).build();
        apple.expect(times(5), anything())
                .andRespond(withException(new HttpTimeoutException("Apple timed out")));

        var transport = builder.build();
        var client = new AppleClient(transport, transport, new ObjectMapper(), 5);
        var api = MockMvcBuilders.standaloneSetup(new AppController(new AppService(client)))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        for (int attempt = 1; attempt <= 5; attempt++) {
            var result = api.perform(get(path)).andExpect(status().isInternalServerError()).andReturn();
            assertThat(result.getResolvedException()).hasRootCauseInstanceOf(HttpTimeoutException.class);
        }

        api.perform(get(path))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("APPLE_UNAVAILABLE"));
        apple.verify();
    }
}
