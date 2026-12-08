package com.obie.apple_search_api.apple.apps;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppController {

    private static final String LIMIT_RANGE = "must be between 1 and 200";

    private final AppService appService;

    public AppController(AppService appService) {
        this.appService = appService;
    }

    @GetMapping("/api/apps/search")
    public List<AppDto> search(@RequestParam @NotBlank String term,
            @RequestParam(defaultValue = "50") @Min(value = 1, message = LIMIT_RANGE) @Max(value = 200, message = LIMIT_RANGE) int limit) {
        return appService.search(term, limit);
    }

    @GetMapping("/api/apps/details")
    public ResponseEntity<AppDetailsDto> details(@RequestParam @Positive long id,
            @RequestParam(defaultValue = "de") @Pattern(regexp = "[A-Za-z]{2}", message = "must be a two-letter country code") String countryCode,
            @RequestParam(defaultValue = "de") @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String language) {
        return ResponseEntity.of(appService.details(id, countryCode, language));
    }
}
