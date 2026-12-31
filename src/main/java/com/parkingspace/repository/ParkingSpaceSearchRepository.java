package com.parkingspace.repository;

import com.parkingspace.entity.ParkingSpace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

public interface ParkingSpaceSearchRepository extends JpaRepository<ParkingSpace, UUID> {

    @Query(
            value = "SELECT ps.id AS id, "
                    + "       ps.title AS title, "
                    + "       ps.description AS description, "
                    + "       ps.address_line1 AS addressLine1, "
                    + "       ps.city AS city, "
                    + "       ps.state AS state, "
                    + "       ps.postal_code AS postalCode, "
                    + "       ps.latitude AS latitude, "
                    + "       ps.longitude AS longitude, "
                    + "       ROUND(CAST(ST_Distance(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography) / 1000.0 AS numeric), 2) AS distanceKm, "
                    + "       ps.hourly_price AS hourlyPrice, "
                    + "       ps.daily_price AS dailyPrice, "
                    + "       ROUND((ps.hourly_price + CASE WHEN :evChargingRequired THEN ps.ev_charging_hourly_price ELSE 0 END) * :billedHours, 2) AS estimatedTotalPrice, "
                    + "       ps.ev_charging_available AS evChargingAvailable, "
                    + "       ps.ev_charger_type AS evChargerType, "
                    + "       ps.ev_charging_hourly_price AS evChargingHourlyPrice "
                    + "FROM parking_spaces ps "
                    + "WHERE ps.status = 'ACTIVE' "
                    + "  AND ST_DWithin(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography, :radiusMeters) "
                    + "  AND EXISTS ( "
                    + "        SELECT 1 FROM parking_space_vehicle_types psvt "
                    + "        WHERE psvt.parking_space_id = ps.id AND psvt.vehicle_type = :vehicleType "
                    + "      ) "
                    + "  AND (:evChargingRequired = FALSE OR ps.ev_charging_available = TRUE) "
                    + "  AND (CAST(:maxHourlyBudget AS numeric) IS NULL OR ps.hourly_price <= :maxHourlyBudget) "
                    + "  AND ( "
                    + "        CAST(:maxTotalBudget AS numeric) IS NULL "
                    + "        OR ((ps.hourly_price + CASE WHEN :evChargingRequired THEN ps.ev_charging_hourly_price ELSE 0 END) * :billedHours) <= :maxTotalBudget "
                    + "      ) "
                    + "  AND EXISTS ( "
                    + "        SELECT 1 FROM parking_availability pa "
                    + "        WHERE pa.parking_space_id = ps.id "
                    + "          AND pa.day_of_week = :dayOfWeek "
                    + "          AND pa.is_available = TRUE "
                    + "          AND pa.start_time <= :startLocalTime "
                    + "          AND pa.end_time >= :endLocalTime "
                    + "      ) "
                    + "  AND NOT EXISTS ( "
                    + "        SELECT 1 FROM bookings b "
                    + "        WHERE b.parking_space_id = ps.id "
                    + "          AND b.status IN ('PENDING', 'CONFIRMED', 'ACTIVE') "
                    + "          AND b.start_time < :bookingEnd "
                    + "          AND b.end_time > :bookingStart "
                    + "      ) "
                    + "ORDER BY ST_Distance(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography) ASC",
            countQuery = "SELECT COUNT(*) "
                    + "FROM parking_spaces ps "
                    + "WHERE ps.status = 'ACTIVE' "
                    + "  AND ST_DWithin(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography, :radiusMeters) "
                    + "  AND EXISTS ( "
                    + "        SELECT 1 FROM parking_space_vehicle_types psvt "
                    + "        WHERE psvt.parking_space_id = ps.id AND psvt.vehicle_type = :vehicleType "
                    + "      ) "
                    + "  AND (:evChargingRequired = FALSE OR ps.ev_charging_available = TRUE) "
                    + "  AND (CAST(:maxHourlyBudget AS numeric) IS NULL OR ps.hourly_price <= :maxHourlyBudget) "
                    + "  AND ( "
                    + "        CAST(:maxTotalBudget AS numeric) IS NULL "
                    + "        OR ((ps.hourly_price + CASE WHEN :evChargingRequired THEN ps.ev_charging_hourly_price ELSE 0 END) * :billedHours) <= :maxTotalBudget "
                    + "      ) "
                    + "  AND EXISTS ( "
                    + "        SELECT 1 FROM parking_availability pa "
                    + "        WHERE pa.parking_space_id = ps.id "
                    + "          AND pa.day_of_week = :dayOfWeek "
                    + "          AND pa.is_available = TRUE "
                    + "          AND pa.start_time <= :startLocalTime "
                    + "          AND pa.end_time >= :endLocalTime "
                    + "      ) "
                    + "  AND NOT EXISTS ( "
                    + "        SELECT 1 FROM bookings b "
                    + "        WHERE b.parking_space_id = ps.id "
                    + "          AND b.status IN ('PENDING', 'CONFIRMED', 'ACTIVE') "
                    + "          AND b.start_time < :bookingEnd "
                    + "          AND b.end_time > :bookingStart "
                    + "      )",
            nativeQuery = true
    )
    Page<NearbyParkingProjection> searchNearbyAvailableSpaces(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("vehicleType") String vehicleType,
            @Param("dayOfWeek") String dayOfWeek,
            @Param("startLocalTime") LocalTime startLocalTime,
            @Param("endLocalTime") LocalTime endLocalTime,
            @Param("bookingStart") Instant bookingStart,
            @Param("bookingEnd") Instant bookingEnd,
            @Param("evChargingRequired") boolean evChargingRequired,
            @Param("maxHourlyBudget") BigDecimal maxHourlyBudget,
            @Param("maxTotalBudget") BigDecimal maxTotalBudget,
            @Param("billedHours") BigDecimal billedHours,
            Pageable pageable
    );
}
