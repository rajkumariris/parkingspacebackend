package com.parkingspace.dto.response;

import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Parking space listing details")
public class ParkingSpaceResponse {

    @Schema(description = "Parking space ID")
    private UUID id;

    @Schema(description = "Owner user ID")
    private UUID ownerId;

    @Schema(description = "Owner full name")
    private String ownerName;

    @Schema(description = "Listing title")
    private String title;

    @Schema(description = "Listing description")
    private String description;

    @Schema(description = "Street address")
    private String addressLine1;

    @Schema(description = "Apartment, suite, or unit")
    private String addressLine2;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State or province")
    private String state;

    @Schema(description = "Postal code")
    private String postalCode;

    @Schema(description = "Country")
    private String country;

    @Schema(description = "Latitude")
    private BigDecimal latitude;

    @Schema(description = "Longitude")
    private BigDecimal longitude;

    @Schema(description = "Length in meters")
    private BigDecimal lengthMeters;

    @Schema(description = "Width in meters")
    private BigDecimal widthMeters;

    @Schema(description = "Height clearance in meters")
    private BigDecimal heightMeters;

    @Schema(description = "Hourly rental price")
    private BigDecimal hourlyPrice;

    @Schema(description = "Daily rental price")
    private BigDecimal dailyPrice;

    @Schema(description = "Current listing status")
    private ListingStatus status;

    @Schema(description = "Supported vehicle types")
    private Set<VehicleType> supportedVehicleTypes;

    @Schema(description = "Weekly availability schedules")
    private List<AvailabilityScheduleResponse> availabilities;

    @Schema(description = "Listing photos")
    private List<ParkingPhotoResponse> photos;

    @Schema(description = "Creation timestamp (UTC)")
    private Instant createdAt;

    @Schema(description = "Last update timestamp (UTC)")
    private Instant updatedAt;
}
