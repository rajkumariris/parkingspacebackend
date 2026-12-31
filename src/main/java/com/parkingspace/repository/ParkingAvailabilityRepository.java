package com.parkingspace.repository;

import com.parkingspace.entity.ParkingAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ParkingAvailabilityRepository extends JpaRepository<ParkingAvailability, UUID> {

    List<ParkingAvailability> findAllByParkingSpaceId(UUID parkingSpaceId);

    void deleteAllByParkingSpaceId(UUID parkingSpaceId);
}
