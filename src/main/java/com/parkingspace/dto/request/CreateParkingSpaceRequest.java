package com.parkingspace.dto.request;

import com.parkingspace.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to register a new parking space")
public class CreateParkingSpaceRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Schema(description = "Short descriptive title", example = "Covered Driveway Near Downtown", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Schema(description = "Detailed description of access, lighting, and EV charger info", example = "Private paved driveway with 24/7 CCTV and Level-2 EV charger.")
    private String description;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 must not exceed 255 characters")
    @Schema(description = "Street address", example = "742 Evergreen Terrace", requiredMode = Schema.RequiredMode.REQUIRED)
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    @Schema(description = "Apartment, suite, or unit", example = "Unit B")
    private String addressLine2;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Schema(description = "City", example = "Seattle", requiredMode = Schema.RequiredMode.REQUIRED)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    @Schema(description = "State or province", example = "WA", requiredMode = Schema.RequiredMode.REQUIRED)
    private String state;

    @NotBlank(message = "Postal code is required")
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    @Schema(description = "Postal / ZIP code", example = "98101", requiredMode = Schema.RequiredMode.REQUIRED)
    private String postalCode;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Schema(description = "Country", example = "USA", requiredMode = Schema.RequiredMode.REQUIRED)
    private String country;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    @Schema(description = "Geographic latitude", example = "47.606209", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    @Schema(description = "Geographic longitude", example = "-122.332071", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal longitude;

    @NotNull(message = "Length is required")
    @Positive(message = "Length must be positive")
    @Schema(description = "Parking space length in meters", example = "5.50", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal lengthMeters;

    @NotNull(message = "Width is required")
    @Positive(message = "Width must be positive")
    @Schema(description = "Parking space width in meters", example = "2.60", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal widthMeters;

    @NotNull(message = "Height is required")
    @Positive(message = "Height must be positive")
    @Schema(description = "Clearance height in meters", example = "2.20", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal heightMeters;

    @NotNull(message = "Hourly price is required")
    @PositiveOrZero(message = "Hourly price cannot be negative")
    @Schema(description = "Hourly rental price", example = "5.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal hourlyPrice;

    @NotNull(message = "Daily price is required")
    @PositiveOrZero(message = "Daily price cannot be negative")
    @Schema(description = "Daily rental price", example = "30.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal dailyPrice;

    @NotEmpty(message = "At least one supported vehicle type is required")
    @Schema(description = "Supported vehicle types", example = "[\"CAR\", \"SUV\"]", requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<@NotNull(message = "Vehicle type cannot be null") VehicleType> supportedVehicleTypes;

    @Valid
    @NotEmpty(message = "At least one availability schedule is required")
    @Schema(description = "Weekly availability schedules", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AvailabilityScheduleRequest> availabilities;
}
