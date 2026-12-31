package com.parkingspace.service;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface ParkingSearchService {

    PagedResponse<NearbyParkingSpaceResponse> searchNearbyParkingSpaces(
            NearbyParkingSearchRequest request,
            Pageable pageable
    );
}
