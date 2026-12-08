package com.obie.apple_search_api.security;

import com.obie.apple_search_api.shared.error.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.util.Assert;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {

    @Bean
    @ConditionalOnBooleanProperty(name = "app.security.enabled", matchIfMissing = true)
    InMemoryUserDetailsManager adminUser(@Value("${app.admin.password}") String password) {
        Assert.hasText(password, "app.admin.password must contain a password");
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var admin = User.withUsername("admin").password(encoder.encode(password)).roles("ADMIN").build();
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    @ConditionalOnBooleanProperty(name = "app.security.enabled", matchIfMissing = true)
    SecurityFilterChain sessionSecurity(HttpSecurity http, ObjectMapper mapper) throws Exception {
        var api = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
        return http
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .formLogin(form -> form.defaultSuccessUrl("/swagger-ui.html").permitAll())
                .logout(logout -> logout.permitAll())
                .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor((request, response, ex) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    mapper.writeValue(response.getOutputStream(),
                            new ApiError("UNAUTHENTICATED", "Sign in to access this API."));
                }, api))
                .build();
    }

    @Bean
    @ConditionalOnBooleanProperty(name = "app.security.enabled", havingValue = false)
    SecurityFilterChain publicAccess(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll()).build();
    }
}
