package com.parkingspace.integration;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.entity.Booking;
import com.parkingspace.entity.ParkingAvailability;
import com.parkingspace.entity.ParkingSpace;
import com.parkingspace.entity.User;
import com.parkingspace.enums.BookingStatus;
import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.UserRole;
import com.parkingspace.enums.VehicleType;
import com.parkingspace.repository.BookingRepository;
import com.parkingspace.repository.ParkingSpaceRepository;
import com.parkingspace.repository.UserRepository;
import com.parkingspace.service.ParkingSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class ParkingSearchIntegrationTest {

    private static final DockerImageName POSTGIS_IMAGE = DockerImageName
            .parse("postgis/postgis:16-3.4")
            .asCompatibleSubstituteFor("postgres");

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGIS_IMAGE)
            .withDatabaseName("parking_space_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ParkingSearchService parkingSearchService;

    @Autowired
    private ParkingSpaceRepository parkingSpaceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    private User owner;
    private User renter;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        parkingSpaceRepository.deleteAll();
        userRepository.deleteAll();

        owner = userRepository.save(User.builder()
                .email("jpnagar-owner@example.com")
                .passwordHash("hashed")
                .fullName("JP Nagar Owner")
                .role(UserRole.HOMEOWNER)
                .build());

        renter = userRepository.save(User.builder()
                .email("renter@example.com")
                .passwordHash("hashed")
                .fullName("Car Renter")
                .role(UserRole.DRIVER)
                .build());
    }

    @Test
    void searchNearbyParkingSpaces_FiltersByRadiusEvBudgetAvailabilityAndBookings() {
        // 1. Matching space in JP Nagar (~1 km away), EV enabled, total = (60 + 20) * 3 = 240 <= 300
        ParkingSpace matching = createSpace("Matching JP Nagar EV", 12.9150, 77.5855, true,
                BigDecimal.valueOf(60), BigDecimal.valueOf(20), Set.of(VehicleType.CAR, VehicleType.SUV));

        // 2. Over budget: (100 + 20) * 3 = 360 > 300
        createSpace("Over Budget EV", 12.9100, 77.5860, true,
                BigDecimal.valueOf(100), BigDecimal.valueOf(20), Set.of(VehicleType.CAR));

        // 3. No EV charger
        createSpace("No EV Charger", 12.9080, 77.5852, false,
                BigDecimal.valueOf(50), BigDecimal.ZERO, Set.of(VehicleType.CAR));

        // 4. Conflicting active booking
        ParkingSpace booked = createSpace("Already Booked EV", 12.9090, 77.5855, true,
                BigDecimal.valueOf(50), BigDecimal.valueOf(20), Set.of(VehicleType.CAR));
        bookingRepository.save(Booking.builder()
                .parkingSpace(booked)
                .renter(renter)
                .startTime(LocalDateTime.of(2027, 1, 5, 11, 0).toInstant(ZoneOffset.UTC))
                .endTime(LocalDateTime.of(2027, 1, 5, 12, 0).toInstant(ZoneOffset.UTC))
                .status(BookingStatus.CONFIRMED)
                .build());

        NearbyParkingSearchRequest request = NearbyParkingSearchRequest.builder()
                .latitude(BigDecimal.valueOf(12.9077))
                .longitude(BigDecimal.valueOf(77.5851))
                .radiusKm(BigDecimal.valueOf(5.0))
                .startTime(LocalDateTime.of(2027, 1, 5, 10, 0))
                .endTime(LocalDateTime.of(2027, 1, 5, 13, 0))
                .vehicleType(VehicleType.CAR)
                .evChargingRequired(true)
                .maxTotalBudget(BigDecimal.valueOf(300))
                .build();

        PagedResponse<NearbyParkingSpaceResponse> result =
                parkingSearchService.searchNearbyParkingSpaces(request, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(matching.getId());
        assertThat(result.getContent().get(0).getEstimatedTotalPrice()).isEqualByComparingTo("240.00");
    }

    private ParkingSpace createSpace(
            String title,
            double lat,
            double lng,
            boolean evAvailable,
            BigDecimal hourlyPrice,
            BigDecimal evHourlyPrice,
            Set<VehicleType> vehicleTypes
    ) {
        ParkingSpace space = ParkingSpace.builder()
                .owner(owner)
                .title(title)
                .addressLine1("100 Main Rd")
                .city("Bangalore")
                .state("KA")
                .postalCode("560078")
                .country("India")
                .latitude(BigDecimal.valueOf(lat))
                .longitude(BigDecimal.valueOf(lng))
                .location(geometryFactory.createPoint(new Coordinate(lng, lat)))
                .lengthMeters(BigDecimal.valueOf(5.5))
                .widthMeters(BigDecimal.valueOf(2.6))
                .heightMeters(BigDecimal.valueOf(2.2))
                .hourlyPrice(hourlyPrice)
                .dailyPrice(BigDecimal.valueOf(500))
                .evChargingAvailable(evAvailable)
                .evChargerType(evAvailable ? "LEVEL_2" : null)
                .evChargingHourlyPrice(evHourlyPrice)
                .status(ListingStatus.ACTIVE)
                .supportedVehicleTypes(vehicleTypes)
                .build();

        space.addAvailability(ParkingAvailability.builder()
                .dayOfWeek(DayOfWeek.TUESDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(20, 0))
                .available(true)
                .build());

        return parkingSpaceRepository.save(space);
    }
}
