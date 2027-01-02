package com.parkingspace.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Availability time window for a parking space (specific date or recurring weekly)")
public class AvailabilityScheduleRequest {

    @Schema(description = "Optional specific date (YYYY-MM-DD); if omitted, applies weekly on dayOfWeek", example = "2027-01-05")
    private LocalDate availableDate;

    @Schema(description = "Day of the week (optional if availableDate is provided)", example = "TUESDAY")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "Start time is required")
    @Schema(description = "Start time in HH:mm:ss format", example = "08:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Schema(description = "End time in HH:mm:ss format", example = "18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime endTime;

    @Builder.Default
    @Schema(description = "Whether the slot is available for booking", example = "true")
    private boolean available = true;

    @AssertTrue(message = "Either availableDate or dayOfWeek must be provided")
    @Schema(hidden = true)
    public boolean isDateOrDayProvided() {
        return availableDate != null || dayOfWeek != null;
    }

    @AssertTrue(message = "dayOfWeek must match availableDate when both are provided")
    @Schema(hidden = true)
    public boolean isDayMatchingDate() {
        if (availableDate != null && dayOfWeek != null) {
            return availableDate.getDayOfWeek() == dayOfWeek;
        }
        return true;
    }

    @AssertTrue(message = "Availability start time must be before end time")
    @Schema(hidden = true)
    public boolean isTimeRangeValid() {
        if (startTime == null || endTime == null) {
            return true;
        }
        return startTime.isBefore(endTime);
    }
}
