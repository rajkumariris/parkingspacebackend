package com.parkingspace.repository;

import com.parkingspace.entity.ParkingSpace;
import com.parkingspace.enums.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, UUID> {

    @EntityGraph(attributePaths = {"owner", "supportedVehicleTypes"})
    Optional<ParkingSpace> findByIdAndStatusNot(UUID id, ListingStatus excludedStatus);

    @EntityGraph(attributePaths = {"owner", "supportedVehicleTypes"})
    Page<ParkingSpace> findAllByOwnerIdAndStatusNot(
            UUID ownerId,
            ListingStatus excludedStatus,
            Pageable pageable
    );

    @Query(
            value = "SELECT * "
                    + "FROM parking_spaces ps "
                    + "WHERE ps.status = 'ACTIVE' "
                    + "  AND ST_DWithin("
                    + "        ps.location, "
                    + "        ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography, "
                    + "        :radiusMeters"
                    + "      ) "
                    + "ORDER BY ST_Distance("
                    + "        ps.location, "
                    + "        ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)\\:\\:geography"
                    + "      ) ASC",
            nativeQuery = true
    )
    List<ParkingSpace> findNearbyActiveSpaces(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters
    );
}
