package com.parkingspace.service.impl;

import com.parkingspace.dto.request.AvailabilityScheduleRequest;
import com.parkingspace.dto.request.CreateParkingSpaceRequest;
import com.parkingspace.dto.request.UpdateListingStatusRequest;
import com.parkingspace.dto.request.UpdateParkingSpaceRequest;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.dto.response.ParkingSpaceResponse;
import com.parkingspace.entity.ParkingSpace;
import com.parkingspace.entity.User;
import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.UserRole;
import com.parkingspace.enums.VehicleType;
import com.parkingspace.exception.BusinessRuleViolationException;
import com.parkingspace.exception.DuplicateResourceException;
import com.parkingspace.mapper.ParkingSpaceMapper;
import com.parkingspace.repository.BookingRepository;
import com.parkingspace.repository.ParkingSpaceRepository;
import com.parkingspace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSpaceServiceImplTest {

    @Mock
    private ParkingSpaceRepository parkingSpaceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Spy
    private ParkingSpaceMapper parkingSpaceMapper = new ParkingSpaceMapper();

    @InjectMocks
    private ParkingSpaceServiceImpl parkingSpaceService;

    private UUID homeownerId;
    private UUID otherUserId;
    private User homeowner;

    @BeforeEach
    void setUp() {
        homeownerId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();
        homeowner = User.builder()
                .id(homeownerId)
                .email("owner@example.com")
                .passwordHash("hashed")
                .fullName("Jane Homeowner")
                .role(UserRole.HOMEOWNER)
                .enabled(true)
                .build();
    }

    @Test
    void createParkingSpace_Success() {
        CreateParkingSpaceRequest request = buildCreateRequest(List.of(
                AvailabilityScheduleRequest.builder()
                        .dayOfWeek(DayOfWeek.MONDAY)
                        .startTime(LocalTime.of(8, 0))
                        .endTime(LocalTime.of(18, 0))
                        .available(true)
                        .build()
        ));

        when(userRepository.findById(homeownerId)).thenReturn(Optional.of(homeowner));
        when(parkingSpaceRepository.save(any(ParkingSpace.class))).thenAnswer(invocation -> {
            ParkingSpace space = invocation.getArgument(0);
            space.setId(UUID.randomUUID());
            return space;
        });

        ParkingSpaceResponse response = parkingSpaceService.createParkingSpace(homeownerId, request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getOwnerId()).isEqualTo(homeownerId);
        assertThat(response.getTitle()).isEqualTo("Covered Driveway");
        assertThat(response.getStatus()).isEqualTo(ListingStatus.ACTIVE);
        assertThat(response.getSupportedVehicleTypes()).containsExactlyInAnyOrder(VehicleType.CAR, VehicleType.SUV);
        assertThat(response.getAvailabilities()).hasSize(1);
        verify(parkingSpaceRepository).save(any(ParkingSpace.class));
    }

    @Test
    void createParkingSpace_WithSpecificDatesOnSameWeekday_Success() {
        CreateParkingSpaceRequest request = buildCreateRequest(List.of(
                AvailabilityScheduleRequest.builder()
                        .availableDate(LocalDate.of(2027, 1, 5))
                        .startTime(LocalTime.of(8, 0))
                        .endTime(LocalTime.of(18, 0))
                        .available(true)
                        .build(),
                AvailabilityScheduleRequest.builder()
                        .availableDate(LocalDate.of(2027, 1, 12))
                        .startTime(LocalTime.of(8, 0))
                        .endTime(LocalTime.of(18, 0))
                        .available(true)
                        .build()
        ));

        when(userRepository.findById(homeownerId)).thenReturn(Optional.of(homeowner));
        when(parkingSpaceRepository.save(any(ParkingSpace.class))).thenAnswer(invocation -> {
            ParkingSpace space = invocation.getArgument(0);
            space.setId(UUID.randomUUID());
            return space;
        });

        ParkingSpaceResponse response = parkingSpaceService.createParkingSpace(homeownerId, request);

        assertThat(response.getAvailabilities()).hasSize(2);
        assertThat(response.getAvailabilities().get(0).getAvailableDate()).isEqualTo(LocalDate.of(2027, 1, 5));
        assertThat(response.getAvailabilities().get(0).getDayOfWeek()).isEqualTo(DayOfWeek.TUESDAY);
    }

    @Test
    void createParkingSpace_NonHomeowner_ThrowsAccessDenied() {
        User driver = User.builder()
                .id(otherUserId)
                .email("driver@example.com")
                .passwordHash("hashed")
                .fullName("Bob Driver")
                .role(UserRole.DRIVER)
                .enabled(true)
                .build();

        CreateParkingSpaceRequest request = buildCreateRequest(List.of(
                AvailabilityScheduleRequest.builder()
                        .dayOfWeek(DayOfWeek.MONDAY)
                        .startTime(LocalTime.of(8, 0))
                        .endTime(LocalTime.of(18, 0))
                        .build()
        ));

        when(userRepository.findById(otherUserId)).thenReturn(Optional.of(driver));

        assertThatThrownBy(() -> parkingSpaceService.createParkingSpace(otherUserId, request))
                .isInstanceOf(AccessDeniedException.class);
        verify(parkingSpaceRepository, never()).save(any());
    }

    @Test
    void createParkingSpace_DuplicateAvailability_ThrowsDuplicateResource() {
        AvailabilityScheduleRequest slot = AvailabilityScheduleRequest.builder()
                .dayOfWeek(DayOfWeek.TUESDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(17, 0))
                .build();

        CreateParkingSpaceRequest request = buildCreateRequest(List.of(slot, slot));
        when(userRepository.findById(homeownerId)).thenReturn(Optional.of(homeowner));

        assertThatThrownBy(() -> parkingSpaceService.createParkingSpace(homeownerId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Duplicate availability schedule");
        verify(parkingSpaceRepository, never()).save(any());
    }

    @Test
    void createParkingSpace_OverlappingAvailability_ThrowsBusinessRuleViolation() {
        CreateParkingSpaceRequest request = buildCreateRequest(List.of(
                AvailabilityScheduleRequest.builder()
                        .dayOfWeek(DayOfWeek.WEDNESDAY)
                        .startTime(LocalTime.of(8, 0))
                        .endTime(LocalTime.of(14, 0))
                        .build(),
                AvailabilityScheduleRequest.builder()
                        .dayOfWeek(DayOfWeek.WEDNESDAY)
                        .startTime(LocalTime.of(12, 0))
                        .endTime(LocalTime.of(18, 0))
                        .build()
        ));
        when(userRepository.findById(homeownerId)).thenReturn(Optional.of(homeowner));

        assertThatThrownBy(() -> parkingSpaceService.createParkingSpace(homeownerId, request))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Overlapping availability schedules");
    }

    @Test
    void updateParkingSpace_AnotherOwner_ThrowsAccessDenied() {
        UUID spaceId = UUID.randomUUID();
        ParkingSpace existing = buildExistingSpace(spaceId, homeowner);

        UpdateParkingSpaceRequest updateRequest = UpdateParkingSpaceRequest.builder()
                .title("Updated Title")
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
                .hourlyPrice(BigDecimal.valueOf(6.0))
                .dailyPrice(BigDecimal.valueOf(35.0))
                .supportedVehicleTypes(Set.of(VehicleType.CAR))
                .availabilities(List.of(
                        AvailabilityScheduleRequest.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .startTime(LocalTime.of(8, 0))
                                .endTime(LocalTime.of(18, 0))
                                .build()
                ))
                .build();

        when(parkingSpaceRepository.findByIdAndStatusNot(spaceId, ListingStatus.DELETED))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> parkingSpaceService.updateParkingSpace(spaceId, otherUserId, updateRequest))
                .isInstanceOf(AccessDeniedException.class);
        verify(parkingSpaceRepository, never()).save(any());
    }

    @Test
    void getMyListings_ReturnsOwnerListings() {
        UUID spaceId = UUID.randomUUID();
        ParkingSpace existing = buildExistingSpace(spaceId, homeowner);
        Pageable pageable = PageRequest.of(0, 10);

        when(parkingSpaceRepository.findAllByOwnerIdAndStatusNot(homeownerId, ListingStatus.DELETED, pageable))
                .thenReturn(new PageImpl<>(List.of(existing), pageable, 1));

        PagedResponse<ParkingSpaceResponse> result = parkingSpaceService.getMyListings(homeownerId, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(spaceId);
    }

    @Test
    void updateListingStatus_Deactivate_Success() {
        UUID spaceId = UUID.randomUUID();
        ParkingSpace existing = buildExistingSpace(spaceId, homeowner);

        when(parkingSpaceRepository.findByIdAndStatusNot(spaceId, ListingStatus.DELETED))
                .thenReturn(Optional.of(existing));
        when(parkingSpaceRepository.save(any(ParkingSpace.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ParkingSpaceResponse response = parkingSpaceService.updateListingStatus(
                spaceId,
                homeownerId,
                new UpdateListingStatusRequest(ListingStatus.INACTIVE)
        );

        assertThat(response.getStatus()).isEqualTo(ListingStatus.INACTIVE);
    }

    @Test
    void deleteParkingSpace_WithActiveBookings_ThrowsBusinessRuleViolation() {
        UUID spaceId = UUID.randomUUID();
        ParkingSpace existing = buildExistingSpace(spaceId, homeowner);

        when(parkingSpaceRepository.findByIdAndStatusNot(spaceId, ListingStatus.DELETED))
                .thenReturn(Optional.of(existing));
        when(bookingRepository.existsByParkingSpaceIdAndStatusIn(eq(spaceId), anyCollection()))
                .thenReturn(true);

        assertThatThrownBy(() -> parkingSpaceService.deleteParkingSpace(spaceId, homeownerId))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("active or upcoming bookings");
        verify(parkingSpaceRepository, never()).save(any());
    }

    private CreateParkingSpaceRequest buildCreateRequest(List<AvailabilityScheduleRequest> availabilities) {
        return CreateParkingSpaceRequest.builder()
                .title("Covered Driveway")
                .description("Private driveway with CCTV")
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
                .availabilities(availabilities)
                .build();
    }

    private ParkingSpace buildExistingSpace(UUID spaceId, User owner) {
        return ParkingSpace.builder()
                .id(spaceId)
                .owner(owner)
                .title("Covered Driveway")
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
                .status(ListingStatus.ACTIVE)
                .supportedVehicleTypes(Set.of(VehicleType.CAR))
                .build();
    }
}
