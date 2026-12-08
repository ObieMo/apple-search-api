package com.obie.apple_search_api.client.apple.config;

import java.net.http.HttpClient;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class AppleClientConfiguration {

    @Bean
    @ConfigurationProperties("apple.client.search")
    AppleClientProperties appleSearchProperties() {
        return new AppleClientProperties();
    }

    @Bean
    @ConfigurationProperties("apple.client.mdm-lookup")
    AppleClientProperties appleMdmLookupProperties() {
        return new AppleClientProperties();
    }

    @Bean
    RestClient appleSearchRestClient(RestClient.Builder builder,
            @Qualifier("appleSearchProperties") AppleClientProperties properties) {
        return createClient(builder, properties);
    }

    @Bean
    RestClient appleMdmRestClient(RestClient.Builder builder,
            @Qualifier("appleMdmLookupProperties") AppleClientProperties properties) {
        return createClient(builder, properties);
    }

    private RestClient createClient(RestClient.Builder builder, AppleClientProperties properties) {
        var httpClient = HttpClient.newBuilder().connectTimeout(properties.getConnectTimeout()).build();
        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(properties.getReadTimeout());
        return builder.requestFactory(factory).build();
    }
}
