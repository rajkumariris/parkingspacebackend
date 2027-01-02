package com.parkingspace.service.impl;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.repository.NearbyParkingProjection;
import com.parkingspace.repository.ParkingSpaceSearchRepository;
import com.parkingspace.service.ParkingSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        double radiusMeters = request.getRadiusKm().doubleValue() * METERS_PER_KM;
        String vehicleType = request.getVehicleType() != null ? request.getVehicleType().name() : null;

        Page<NearbyParkingProjection> page = parkingSpaceSearchRepository.searchNearbySpaces(
                request.getLatitude().doubleValue(),
                request.getLongitude().doubleValue(),
                radiusMeters,
                vehicleType,
                request.isEvChargingRequired(),
                request.getMaxHourlyBudget(),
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
                .status(projection.getStatus())
                .occupied(projection.getOccupied())
                .evChargingAvailable(projection.getEvChargingAvailable())
                .evChargerType(projection.getEvChargerType())
                .evChargingHourlyPrice(projection.getEvChargingHourlyPrice())
                .build();
    }
}
