package com.obie.apple_search_api.apple.apps;

import java.util.List;

import com.obie.apple_search_api.shared.SuccessResponse;
import com.obie.apple_search_api.shared.error.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@ApiResponse(responseCode = "200", description = "Success", useReturnTypeSchema = true)
@ApiResponse(responseCode = "400", description = "Invalid request parameters",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "401", description = "Sign in required",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "500", description = "Internal server error",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "503", description = "Apple is temporarily unavailable",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
@RestController
public class AppController {

    private static final String LIMIT_RANGE = "must be between 1 and 200";

    private final AppService appService;

    public AppController(AppService appService) {
        this.appService = appService;
    }

    @ApiResponse(responseCode = "502", description = "Invalid Apple search response",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/api/apps/search")
    public SuccessResponse<List<AppDto>> search(@RequestParam @NotBlank String term,
            @RequestParam(defaultValue = "50") @Min(value = 1, message = LIMIT_RANGE) @Max(value = 200, message = LIMIT_RANGE) int limit) {
        return new SuccessResponse<>(appService.search(term, limit));
    }

    @ApiResponse(responseCode = "404", description = "App not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/api/apps/details")
    public SuccessResponse<AppDetailsDto> details(@RequestParam @Positive long id,
            @RequestParam(defaultValue = "de") @Pattern(regexp = "[A-Za-z]{2}", message = "must be a two-letter country code") String countryCode,
            @RequestParam(defaultValue = "de") @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String language) {
        return new SuccessResponse<>(appService.details(id, countryCode, language).orElseThrow(AppNotFoundException::new));
    }
}
