package com.parkingspace.repository;

import com.parkingspace.entity.ParkingSpace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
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
                    + "       ps.status AS status, "
                    + "       EXISTS ( "
                    + "             SELECT 1 FROM bookings b "
                    + "             WHERE b.parking_space_id = ps.id "
                    + "               AND b.status IN ('CONFIRMED', 'ACTIVE') "
                    + "               AND b.start_time <= NOW() "
                    + "               AND b.end_time > NOW() "
                    + "       ) AS occupied, "
                    + "       ps.ev_charging_available AS evChargingAvailable, "
                    + "       ps.ev_charger_type AS evChargerType, "
                    + "       ps.ev_charging_hourly_price AS evChargingHourlyPrice "
                    + "FROM parking_spaces ps "
                    + "WHERE ps.status IN ('ACTIVE', 'INACTIVE') "
                    + "  AND ST_DWithin(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography, :radiusMeters) "
                    + "  AND (CAST(:vehicleType AS varchar) IS NULL OR EXISTS ( "
                    + "        SELECT 1 FROM parking_space_vehicle_types psvt "
                    + "        WHERE psvt.parking_space_id = ps.id AND psvt.vehicle_type = :vehicleType "
                    + "      )) "
                    + "  AND (:evChargingRequired = FALSE OR ps.ev_charging_available = TRUE) "
                    + "  AND (CAST(:maxHourlyBudget AS numeric) IS NULL OR ps.hourly_price <= :maxHourlyBudget) "
                    + "ORDER BY ST_Distance(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography) ASC",
            countQuery = "SELECT COUNT(*) "
                    + "FROM parking_spaces ps "
                    + "WHERE ps.status IN ('ACTIVE', 'INACTIVE') "
                    + "  AND ST_DWithin(ps.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography, :radiusMeters) "
                    + "  AND (CAST(:vehicleType AS varchar) IS NULL OR EXISTS ( "
                    + "        SELECT 1 FROM parking_space_vehicle_types psvt "
                    + "        WHERE psvt.parking_space_id = ps.id AND psvt.vehicle_type = :vehicleType "
                    + "      )) "
                    + "  AND (:evChargingRequired = FALSE OR ps.ev_charging_available = TRUE) "
                    + "  AND (CAST(:maxHourlyBudget AS numeric) IS NULL OR ps.hourly_price <= :maxHourlyBudget)",
            nativeQuery = true
    )
    Page<NearbyParkingProjection> searchNearbySpaces(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("vehicleType") String vehicleType,
            @Param("evChargingRequired") boolean evChargingRequired,
            @Param("maxHourlyBudget") BigDecimal maxHourlyBudget,
            Pageable pageable
    );
}
