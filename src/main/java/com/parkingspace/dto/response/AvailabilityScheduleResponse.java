package com.parkingspace.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Weekly availability time window response")
public class AvailabilityScheduleResponse {

    @Schema(description = "Availability slot ID")
    private UUID id;

    @Schema(description = "Day of the week", example = "MONDAY")
    private DayOfWeek dayOfWeek;

    @Schema(description = "Start time", example = "08:00:00")
    private LocalTime startTime;

    @Schema(description = "End time", example = "18:00:00")
    private LocalTime endTime;

    @Schema(description = "Whether the slot is available", example = "true")
    private boolean available;
}
