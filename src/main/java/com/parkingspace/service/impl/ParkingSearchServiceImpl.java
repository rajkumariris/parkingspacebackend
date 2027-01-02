package com.parkingspace.service.impl;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.exception.BusinessRuleViolationException;
import com.parkingspace.repository.NearbyParkingProjection;
import com.parkingspace.repository.ParkingSpaceSearchRepository;
import com.parkingspace.service.ParkingSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingSearchServiceImpl implements ParkingSearchService {

    private static final double METERS_PER_KM = 1000.0;

    private final ParkingSpaceSearchRepository parkingSpaceSearchRepository;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NearbyParkingSpaceResponse> searchNearbyParkingSpaces(
            NearbyParkingSearchRequest request,
            Pageable pageable
    ) {
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new BusinessRuleViolationException("Parking start time must be before end time");
        }
        if (!request.getStartTime().toLocalDate().equals(request.getEndTime().toLocalDate())) {
            throw new BusinessRuleViolationException("Search time window must be within the same calendar day");
        }

        long durationMinutes = Duration.between(request.getStartTime(), request.getEndTime()).toMinutes();
        long roundedHours = Math.max(1L, (long) Math.ceil(durationMinutes / 60.0));
        BigDecimal billedHours = BigDecimal.valueOf(roundedHours);

        double radiusMeters = request.getRadiusKm().doubleValue() * METERS_PER_KM;
        Instant bookingStart = request.getStartTime().toInstant(ZoneOffset.UTC);

//
        Instant bookingEnd = request.getEndTime().toInstant(ZoneOffset.UTC);

        Page<NearbyParkingProjection> page = parkingSpaceSearchRepository.searchNearbyAvailableSpaces(
                request.getLatitude().doubleValue(),
                request.getLongitude().doubleValue(),
                radiusMeters,
                request.getVehicleType().name(),
                request.getStartTime().getDayOfWeek().name(),
                request.getStartTime().toLocalTime(),
                request.getEndTime().toLocalTime(),
                bookingStart,
                bookingEnd,
                request.isEvChargingRequired(),
                request.getMaxHourlyBudget(),
                request.getMaxTotalBudget(),
                billedHours,
                pageable
        );

        List<NearbyParkingSpaceResponse> content = page.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return PagedResponse.<NearbyParkingSpaceResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private NearbyParkingSpaceResponse toResponse(NearbyParkingProjection projection) {
        return NearbyParkingSpaceResponse.builder()
                .id(projection.getId())
                .title(projection.getTitle())
                .description(projection.getDescription())
                .addressLine1(projection.getAddressLine1())
                .city(projection.getCity())
                .state(projection.getState())
                .postalCode(projection.getPostalCode())
                .latitude(projection.getLatitude())
                .longitude(projection.getLongitude())
                .distanceKm(projection.getDistanceKm())
                .hourlyPrice(projection.getHourlyPrice())
                .dailyPrice(projection.getDailyPrice())
                .estimatedTotalPrice(projection.getEstimatedTotalPrice())
                .evChargingAvailable(projection.getEvChargingAvailable())
                .evChargerType(projection.getEvChargerType())
                .evChargingHourlyPrice(projection.getEvChargingHourlyPrice())
                .build();
    }
}
