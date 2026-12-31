package com.parkingspace.controller;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.security.CustomUserDetailsService;
import com.parkingspace.security.JwtService;
import com.parkingspace.security.SecurityConfig;
import com.parkingspace.service.ParkingSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParkingSearchController.class)
@Import(SecurityConfig.class)
class ParkingSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParkingSearchService parkingSearchService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void searchNearbyParkingSpaces_ValidQuery_Returns200() throws Exception {
        UUID spaceId = UUID.randomUUID();
        NearbyParkingSpaceResponse item = NearbyParkingSpaceResponse.builder()
                .id(spaceId)
                .title("JP Nagar EV Parking")
                .city("Bangalore")
                .distanceKm(BigDecimal.valueOf(1.40))
                .hourlyPrice(BigDecimal.valueOf(60.00))
                .evChargingHourlyPrice(BigDecimal.valueOf(20.00))
                .estimatedTotalPrice(BigDecimal.valueOf(240.00))
                .evChargingAvailable(true)
                .evChargerType("LEVEL_2")
                .build();

        PagedResponse<NearbyParkingSpaceResponse> paged = PagedResponse.<NearbyParkingSpaceResponse>builder()
                .content(List.of(item))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();

        when(parkingSearchService.searchNearbyParkingSpaces(any(NearbyParkingSearchRequest.class), any(Pageable.class)))
                .thenReturn(paged);

        mockMvc.perform(get("/api/v1/parking-spaces/search")
                        .param("latitude", "12.9077")
                        .param("longitude", "77.5851")
                        .param("radiusKm", "5")
                        .param("startTime", "2027-01-05T10:00:00")
                        .param("endTime", "2027-01-05T13:00:00")
                        .param("vehicleType", "CAR")
                        .param("evChargingRequired", "true")
                        .param("maxTotalBudget", "300"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(spaceId.toString()))
                .andExpect(jsonPath("$.data.content[0].evChargingAvailable").value(true));
    }

    @Test
    void searchNearbyParkingSpaces_InvalidTimeRange_Returns400() throws Exception {
        mockMvc.perform(get("/api/v1/parking-spaces/search")
                        .param("latitude", "12.9077")
                        .param("longitude", "77.5851")
                        .param("radiusKm", "5")
                        .param("startTime", "2027-01-05T14:00:00")
                        .param("endTime", "2027-01-05T13:00:00")
                        .param("vehicleType", "CAR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
