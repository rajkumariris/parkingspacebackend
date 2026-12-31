package com.parkingspace.dto.response;

import com.parkingspace.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication response containing JWT access token and user details")
public class AuthResponse {

    @Schema(description = "JWT access token")
    private String accessToken;

    @Builder.Default
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "Authenticated user ID")
    private UUID userId;

    @Schema(description = "Authenticated user email")
    private String email;

    @Schema(description = "Authenticated user full name")
    private String fullName;

    @Schema(description = "Assigned role")
    private UserRole role;
}
