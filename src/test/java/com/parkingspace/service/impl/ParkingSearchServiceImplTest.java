package com.parkingspace.service.impl;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.enums.VehicleType;
import com.parkingspace.exception.BusinessRuleViolationException;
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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSearchServiceImplTest {

    @Mock
    private ParkingSpaceSearchRepository parkingSpaceSearchRepository;

    @InjectMocks
    private ParkingSearchServiceImpl parkingSearchService;

    @Test
    void searchNearbyParkingSpaces_Success() {
        UUID spaceId = UUID.randomUUID();
        NearbyParkingSearchRequest request = NearbyParkingSearchRequest.builder()
                .latitude(BigDecimal.valueOf(12.9077))
                .longitude(BigDecimal.valueOf(77.5851))
                .radiusKm(BigDecimal.valueOf(5.0))
                .startTime(LocalDateTime.of(2027, 1, 5, 10, 0))
                .endTime(LocalDateTime.of(2027, 1, 5, 13, 0))
                .vehicleType(VehicleType.CAR)
                .evChargingRequired(true)
                .maxTotalBudget(BigDecimal.valueOf(300.00))
                .build();

        NearbyParkingProjection projection = mock(NearbyParkingProjection.class);
        when(projection.getId()).thenReturn(spaceId);
        when(projection.getTitle()).thenReturn("JP Nagar EV Spot");
        when(projection.getDistanceKm()).thenReturn(BigDecimal.valueOf(1.25));
        when(projection.getEstimatedTotalPrice()).thenReturn(BigDecimal.valueOf(240.00));
        when(projection.getEvChargingAvailable()).thenReturn(true);

        Pageable pageable = PageRequest.of(0, 10);
        when(parkingSpaceSearchRepository.searchNearbyAvailableSpaces(
                eq(12.9077),
                eq(77.5851),
                eq(5000.0),
                eq("CAR"),
                eq("TUESDAY"),
                eq(LocalTime.of(10, 0)),
                eq(LocalTime.of(13, 0)),
                any(Instant.class),
                any(Instant.class),
                eq(true),
                eq(null),
                eq(BigDecimal.valueOf(300.00)),
                eq(BigDecimal.valueOf(3)),
                eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(projection), pageable, 1));

        PagedResponse<NearbyParkingSpaceResponse> result =
                parkingSearchService.searchNearbyParkingSpaces(request, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(spaceId);
        assertThat(result.getContent().get(0).getEstimatedTotalPrice()).isEqualByComparingTo("240.00");
        assertThat(result.getContent().get(0).isEvChargingAvailable()).isTrue();
    }

    @Test
    void searchNearbyParkingSpaces_CrossDayWindow_ThrowsBusinessRuleViolation() {
        NearbyParkingSearchRequest request = NearbyParkingSearchRequest.builder()
                .latitude(BigDecimal.valueOf(12.9077))
                .longitude(BigDecimal.valueOf(77.5851))
                .radiusKm(BigDecimal.valueOf(5.0))
                .startTime(LocalDateTime.of(2027, 1, 5, 22, 0))
                .endTime(LocalDateTime.of(2027, 1, 6, 2, 0))
                .vehicleType(VehicleType.CAR)
                .build();

        assertThatThrownBy(() -> parkingSearchService.searchNearbyParkingSpaces(request, PageRequest.of(0, 10)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("same calendar day");

        verify(parkingSpaceSearchRepository, never()).searchNearbyAvailableSpaces(
                any(Double.class), any(Double.class), any(Double.class), any(), any(),
                any(), any(), any(), any(), any(Boolean.class), any(), any(), any(), any()
        );
    }
}
