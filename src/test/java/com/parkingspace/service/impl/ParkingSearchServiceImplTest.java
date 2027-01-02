package com.parkingspace.service.impl;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.VehicleType;
import com.parkingspace.repository.NearbyParkingProjection;
import com.parkingspace.repository.ParkingSpaceSearchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSearchServiceImplTest {

    @Mock
    private ParkingSpaceSearchRepository parkingSpaceSearchRepository;

    @InjectMocks
    private ParkingSearchServiceImpl parkingSearchService;

    @Test
    void searchNearbyParkingSpaces_ReturnsActiveAndOccupiedSpaces() {
        UUID activeId = UUID.randomUUID();
        UUID occupiedId = UUID.randomUUID();

        NearbyParkingSearchRequest request = NearbyParkingSearchRequest.builder()
                .latitude(BigDecimal.valueOf(12.9077))
                .longitude(BigDecimal.valueOf(77.5851))
                .radiusKm(BigDecimal.valueOf(5.0))
                .vehicleType(VehicleType.CAR)
                .evChargingRequired(true)
                .maxHourlyBudget(BigDecimal.valueOf(100.00))
                .build();

        NearbyParkingProjection activeSpace = mock(NearbyParkingProjection.class);
        when(activeSpace.getId()).thenReturn(activeId);
        when(activeSpace.getTitle()).thenReturn("JP Nagar EV Spot");
        when(activeSpace.getDistanceKm()).thenReturn(BigDecimal.valueOf(1.25));
        when(activeSpace.getStatus()).thenReturn(ListingStatus.ACTIVE);
        when(activeSpace.getOccupied()).thenReturn(false);
        when(activeSpace.getEvChargingAvailable()).thenReturn(true);

        NearbyParkingProjection occupiedSpace = mock(NearbyParkingProjection.class);
        when(occupiedSpace.getId()).thenReturn(occupiedId);
        when(occupiedSpace.getTitle()).thenReturn("JP Nagar Occupied Spot");
        when(occupiedSpace.getDistanceKm()).thenReturn(BigDecimal.valueOf(2.10));
        when(occupiedSpace.getStatus()).thenReturn(ListingStatus.ACTIVE);
        when(occupiedSpace.getOccupied()).thenReturn(true);
        when(occupiedSpace.getEvChargingAvailable()).thenReturn(true);

        Pageable pageable = PageRequest.of(0, 10);
        when(parkingSpaceSearchRepository.searchNearbySpaces(
                12.9077,
                77.5851,
                5000.0,
                "CAR",
                true,
                BigDecimal.valueOf(100.00),
                pageable
        )).thenReturn(new PageImpl<>(List.of(activeSpace, occupiedSpace), pageable, 2));

        PagedResponse<NearbyParkingSpaceResponse> result =
                parkingSearchService.searchNearbyParkingSpaces(request, pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).isOccupied()).isFalse();
        assertThat(result.getContent().get(1).isOccupied()).isTrue();
    }

    @Test
    void searchNearbyParkingSpaces_WithoutOptionalFilters_PassesNulls() {
        NearbyParkingSearchRequest request = NearbyParkingSearchRequest.builder()
                .latitude(BigDecimal.valueOf(12.9077))
                .longitude(BigDecimal.valueOf(77.5851))
                .radiusKm(BigDecimal.valueOf(3.0))
                .build();

        Pageable pageable = PageRequest.of(0, 10);
        when(parkingSpaceSearchRepository.searchNearbySpaces(
                12.9077,
                77.5851,
                3000.0,
                null,
                false,
                null,
                pageable
        )).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PagedResponse<NearbyParkingSpaceResponse> result =
                parkingSearchService.searchNearbyParkingSpaces(request, pageable);

        assertThat(result.getTotalElements()).isZero();
    }
}
