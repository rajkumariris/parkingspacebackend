package com.parkingspace.dto.response;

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
@Schema(description = "Parking space photo metadata")
public class ParkingPhotoResponse {

    @Schema(description = "Photo ID")
    private UUID id;

    @Schema(description = "URL of the photo")
    private String photoUrl;

    @Schema(description = "Whether this is the primary listing photo")
    private boolean primary;

    @Schema(description = "Display sort order")
    private int displayOrder;
}
