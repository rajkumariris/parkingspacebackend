package com.parkingspace.dto.response;

import com.parkingspace.enums.ListingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Nearby parking space search result")
public class NearbyParkingSpaceResponse {

    @Schema(description = "Parking space ID")
    private UUID id;

    @Schema(description = "Listing title")
    private String title;

    @Schema(description = "Listing description")
    private String description;

    @Schema(description = "Street address")
    private String addressLine1;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State or province")
    private String state;

    @Schema(description = "Postal code")
    private String postalCode;

    @Schema(description = "Latitude")
    private BigDecimal latitude;

    @Schema(description = "Longitude")
    private BigDecimal longitude;

    @Schema(description = "Distance from search coordinates in kilometres", example = "1.42")
    private BigDecimal distanceKm;

    @Schema(description = "Hourly parking rate")
    private BigDecimal hourlyPrice;

    @Schema(description = "Daily parking rate")
    private BigDecimal dailyPrice;

    @Schema(description = "Listing status (ACTIVE or INACTIVE)")
    private ListingStatus status;

    @Schema(description = "Whether the parking space currently has an active booking")
    private boolean occupied;

    @Schema(description = "Whether EV charging is available")
    private boolean evChargingAvailable;

    @Schema(description = "EV charger type if available", example = "LEVEL_2")
    private String evChargerType;

    @Schema(description = "Additional hourly EV charging price")
    private BigDecimal evChargingHourlyPrice;
}
