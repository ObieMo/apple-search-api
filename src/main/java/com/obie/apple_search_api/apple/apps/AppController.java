package com.obie.apple_search_api.apple.apps;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppController {

    private final AppService appService;

    public AppController(AppService appService) {
        this.appService = appService;
    }

    @GetMapping("/api/apps/search")
    public List<AppDto> search(@RequestParam @NotBlank String term,
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int limit) {
        return appService.search(term, limit);
    }
}
