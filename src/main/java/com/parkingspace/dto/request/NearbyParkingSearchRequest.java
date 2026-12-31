package com.parkingspace.dto.request;

import com.parkingspace.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Search criteria for finding nearby available parking spaces")
public class NearbyParkingSearchRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    @Schema(description = "Current GPS latitude", example = "12.9077", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    @Schema(description = "Current GPS longitude", example = "77.5851", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal longitude;

    @NotNull(message = "Search radius is required")
    @Positive(message = "Search radius must be greater than 0")
    @DecimalMax(value = "100.0", message = "Search radius must not exceed 100 km")
    @Schema(description = "Search radius in kilometres", example = "5.0", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal radiusKm;

    @NotNull(message = "Start date and time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "Parking start date and time (ISO-8601)", example = "2027-01-05T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @NotNull(message = "End date and time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "Parking end date and time (ISO-8601)", example = "2027-01-05T13:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @NotNull(message = "Vehicle type is required")
    @Schema(description = "Vehicle type", example = "CAR", requiredMode = Schema.RequiredMode.REQUIRED)
    private VehicleType vehicleType;

    @Builder.Default
    @Schema(description = "Whether EV charging facility is required", example = "true")
    private boolean evChargingRequired = false;

    @PositiveOrZero(message = "Maximum hourly budget cannot be negative")
    @Schema(description = "Optional maximum hourly budget", example = "100.00")
    private BigDecimal maxHourlyBudget;

    @PositiveOrZero(message = "Maximum total budget cannot be negative")
    @Schema(description = "Optional maximum total budget for the entire duration", example = "300.00")
    private BigDecimal maxTotalBudget;

    @AssertTrue(message = "Parking start time must be before end time")
    @Schema(hidden = true)
    public boolean isTimeRangeValid() {
        if (startTime == null || endTime == null) {
            return true;
        }
        return startTime.isBefore(endTime);
    }
}
