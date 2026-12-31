package com.parkingspace.repository;

import com.parkingspace.entity.Booking;
import com.parkingspace.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    boolean existsByParkingSpaceIdAndStatusIn(UUID parkingSpaceId, Collection<BookingStatus> statuses);
}
