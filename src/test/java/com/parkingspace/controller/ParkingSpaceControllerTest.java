package com.parkingspace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkingspace.dto.request.AvailabilityScheduleRequest;
import com.parkingspace.dto.request.CreateParkingSpaceRequest;
import com.parkingspace.dto.request.UpdateListingStatusRequest;
import com.parkingspace.dto.request.UpdateParkingSpaceRequest;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.dto.response.ParkingSpaceResponse;
import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.UserRole;
import com.parkingspace.enums.VehicleType;
import com.parkingspace.exception.DuplicateResourceException;
import com.parkingspace.security.CustomUserDetailsService;
import com.parkingspace.security.JwtService;
import com.parkingspace.security.SecurityConfig;
import com.parkingspace.security.UserPrincipal;
import com.parkingspace.service.ParkingSpaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParkingSpaceController.class)
@Import(SecurityConfig.class)
class ParkingSpaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ParkingSpaceService parkingSpaceService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private UUID homeownerId;
    private UUID spaceId;
    private UserPrincipal homeownerPrincipal;
    private UserPrincipal driverPrincipal;

    @BeforeEach
    void setUp() {
        homeownerId = UUID.randomUUID();
        spaceId = UUID.randomUUID();
        homeownerPrincipal = new UserPrincipal(
                homeownerId, "owner@example.com", "hashed", UserRole.HOMEOWNER, true
        );
        driverPrincipal = new UserPrincipal(
                UUID.randomUUID(), "driver@example.com", "hashed", UserRole.DRIVER, true
        );
    }

    @Test
    void createParkingSpace_AuthenticatedHomeowner_Returns201() throws Exception {
        CreateParkingSpaceRequest request = validCreateRequest();
        ParkingSpaceResponse response = ParkingSpaceResponse.builder()
                .id(spaceId)
                .ownerId(homeownerId)
                .title(request.getTitle())
                .status(ListingStatus.ACTIVE)
                .build();

        when(parkingSpaceService.createParkingSpace(eq(homeownerId), any(CreateParkingSpaceRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/parking-spaces")
                        .with(user(homeownerPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(spaceId.toString()))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createParkingSpace_InvalidRequest_Returns400WithFieldErrors() throws Exception {
        CreateParkingSpaceRequest invalidRequest = validCreateRequest();
        invalidRequest.setTitle("");
        invalidRequest.setLatitude(BigDecimal.valueOf(95.0));

        mockMvc.perform(post("/api/v1/parking-spaces")
                        .with(user(homeownerPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.latitude").exists());
    }

    @Test
    void createParkingSpace_Unauthenticated_Returns401() throws Exception {
        mockMvc.perform(post("/api/v1/parking-spaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreateRequest())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void createParkingSpace_DriverRole_Returns403() throws Exception {
        mockMvc.perform(post("/api/v1/parking-spaces")
                        .with(user(driverPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreateRequest())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void createParkingSpace_DuplicateAvailability_Returns409() throws Exception {
        when(parkingSpaceService.createParkingSpace(eq(homeownerId), any(CreateParkingSpaceRequest.class)))
                .thenThrow(new DuplicateResourceException("Duplicate availability schedule on MONDAY"));

        mockMvc.perform(post("/api/v1/parking-spaces")
                        .with(user(homeownerPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreateRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Duplicate Resource"));
    }

    @Test
    void updateParkingSpace_AnotherHomeowner_Returns403() throws Exception {
        UpdateParkingSpaceRequest updateRequest = UpdateParkingSpaceRequest.builder()
                .title("Updated")
                .addressLine1("742 Evergreen Terrace")
                .city("Seattle")
                .state("WA")
                .postalCode("98101")
                .country("USA")
                .latitude(BigDecimal.valueOf(47.606209))
                .longitude(BigDecimal.valueOf(-122.332071))
                .lengthMeters(BigDecimal.valueOf(5.5))
                .widthMeters(BigDecimal.valueOf(2.6))
                .heightMeters(BigDecimal.valueOf(2.2))
                .hourlyPrice(BigDecimal.valueOf(5.0))
                .dailyPrice(BigDecimal.valueOf(30.0))
                .supportedVehicleTypes(Set.of(VehicleType.CAR))
                .availabilities(validCreateRequest().getAvailabilities())
                .build();

        when(parkingSpaceService.updateParkingSpace(eq(spaceId), eq(homeownerId), any(UpdateParkingSpaceRequest.class)))
                .thenThrow(new AccessDeniedException("You are not authorized to modify this parking space"));

        mockMvc.perform(put("/api/v1/parking-spaces/{id}", spaceId)
                        .with(user(homeownerPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Access Denied"));
    }

    @Test
    void getMyListings_Returns200() throws Exception {
        ParkingSpaceResponse item = ParkingSpaceResponse.builder()
                .id(spaceId)
                .ownerId(homeownerId)
                .title("Covered Driveway")
                .status(ListingStatus.ACTIVE)
                .build();

        PagedResponse<ParkingSpaceResponse> paged = PagedResponse.<ParkingSpaceResponse>builder()
                .content(List.of(item))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();

        when(parkingSpaceService.getMyListings(eq(homeownerId), any(Pageable.class)))
                .thenReturn(paged);

        mockMvc.perform(get("/api/v1/parking-spaces/my-listings")
                        .with(user(homeownerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(spaceId.toString()));
    }

    @Test
    void updateListingStatus_Deactivate_Returns200() throws Exception {
        ParkingSpaceResponse response = ParkingSpaceResponse.builder()
                .id(spaceId)
                .ownerId(homeownerId)
                .status(ListingStatus.INACTIVE)
                .build();

        when(parkingSpaceService.updateListingStatus(eq(spaceId), eq(homeownerId), any(UpdateListingStatusRequest.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/api/v1/parking-spaces/{id}/status", spaceId)
                        .with(user(homeownerPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateListingStatusRequest(ListingStatus.INACTIVE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    private CreateParkingSpaceRequest validCreateRequest() {
        return CreateParkingSpaceRequest.builder()
                .title("Covered Driveway")
                .description("Private driveway")
                .addressLine1("742 Evergreen Terrace")
                .city("Seattle")
                .state("WA")
                .postalCode("98101")
                .country("USA")
                .latitude(BigDecimal.valueOf(47.606209))
                .longitude(BigDecimal.valueOf(-122.332071))
                .lengthMeters(BigDecimal.valueOf(5.5))
                .widthMeters(BigDecimal.valueOf(2.6))
                .heightMeters(BigDecimal.valueOf(2.2))
                .hourlyPrice(BigDecimal.valueOf(5.0))
                .dailyPrice(BigDecimal.valueOf(30.0))
                .supportedVehicleTypes(Set.of(VehicleType.CAR, VehicleType.SUV))
                .availabilities(List.of(
                        AvailabilityScheduleRequest.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .startTime(LocalTime.of(8, 0))
                                .endTime(LocalTime.of(18, 0))
                                .available(true)
                                .build()
                ))
                .build();
    }
}
