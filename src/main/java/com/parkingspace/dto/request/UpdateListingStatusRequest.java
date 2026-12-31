package com.parkingspace.dto.request;

import com.parkingspace.enums.ListingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to activate or deactivate a parking listing")
public class UpdateListingStatusRequest {

    @NotNull(message = "Listing status is required")
    @Schema(description = "Target listing status (ACTIVE or INACTIVE)", example = "INACTIVE", requiredMode = Schema.RequiredMode.REQUIRED)
    private ListingStatus status;
}
