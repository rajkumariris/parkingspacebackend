package com.parkingspace.service;

import com.parkingspace.dto.request.CreateParkingSpaceRequest;
import com.parkingspace.dto.request.UpdateListingStatusRequest;
import com.parkingspace.dto.request.UpdateParkingSpaceRequest;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.dto.response.ParkingSpaceResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ParkingSpaceService {

    ParkingSpaceResponse createParkingSpace(UUID ownerId, CreateParkingSpaceRequest request);

    ParkingSpaceResponse getParkingSpaceById(UUID parkingSpaceId);

    PagedResponse<ParkingSpaceResponse> getMyListings(UUID ownerId, Pageable pageable);

    ParkingSpaceResponse updateParkingSpace(UUID parkingSpaceId, UUID ownerId, UpdateParkingSpaceRequest request);

    ParkingSpaceResponse updateListingStatus(UUID parkingSpaceId, UUID ownerId, UpdateListingStatusRequest request);

    void deleteParkingSpace(UUID parkingSpaceId, UUID ownerId);
}
