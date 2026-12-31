package com.parkingspace.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API error response")
public class ApiErrorResponse {

    @Builder.Default
    @Schema(description = "Always false for errors", example = "false")
    private boolean success = false;

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Error category", example = "Validation Failed")
    private String error;

    @Schema(description = "Error summary message", example = "One or more fields failed validation")
    private String message;

    @Schema(description = "Request path", example = "/api/v1/parking-spaces")
    private String path;

    @Schema(description = "Field-level validation errors")
    private Map<String, String> fieldErrors;

    @Builder.Default
    @Schema(description = "UTC timestamp")
    private Instant timestamp = Instant.now();
}
