package com.parkingspace.controller;

import com.parkingspace.dto.request.NearbyParkingSearchRequest;
import com.parkingspace.dto.response.ApiErrorResponse;
import com.parkingspace.dto.response.ApiResponse;
import com.parkingspace.dto.response.NearbyParkingSpaceResponse;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.service.ParkingSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parking-spaces/search")
@RequiredArgsConstructor
@Tag(name = "Nearby Parking Search", description = "Geospatial search APIs for vehicle owners")
public class ParkingSearchController {

    private final ParkingSearchService parkingSearchService;

    @GetMapping
    @Operation(
            summary = "Search nearby available parking spaces",
            description = "Finds active parking spaces within the given radius matching vehicle type, availability schedule, EV charging requirement, and budget without booking conflicts."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Nearby parking spaces retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid search parameters", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Invalid search time window", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<PagedResponse<NearbyParkingSpaceResponse>>> searchNearbyParkingSpaces(
            @Valid @ParameterObject @ModelAttribute NearbyParkingSearchRequest request,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable
    ) {
        PagedResponse<NearbyParkingSpaceResponse> response =
                parkingSearchService.searchNearbyParkingSpaces(request, pageable);
        return ResponseEntity.ok(ApiResponse.ok("Nearby parking spaces retrieved successfully", response));
    }
}
