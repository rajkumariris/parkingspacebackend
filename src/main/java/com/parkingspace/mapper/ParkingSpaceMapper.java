package com.parkingspace.mapper;

import com.parkingspace.dto.request.AvailabilityScheduleRequest;
import com.parkingspace.dto.request.CreateParkingSpaceRequest;
import com.parkingspace.dto.request.UpdateParkingSpaceRequest;
import com.parkingspace.dto.response.AvailabilityScheduleResponse;
import com.parkingspace.dto.response.ParkingPhotoResponse;
import com.parkingspace.dto.response.ParkingSpaceResponse;
import com.parkingspace.entity.ParkingAvailability;
import com.parkingspace.entity.ParkingPhoto;
import com.parkingspace.entity.ParkingSpace;
import com.parkingspace.entity.User;
import com.parkingspace.enums.ListingStatus;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

@Component
public class ParkingSpaceMapper {

    private static final int WGS84_SRID = 4326;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), WGS84_SRID);

    public ParkingSpace toEntity(CreateParkingSpaceRequest request, User owner) {
        ParkingSpace parkingSpace = ParkingSpace.builder()
                .owner(owner)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .addressLine1(request.getAddressLine1().trim())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity().trim())
                .state(request.getState().trim())
                .postalCode(request.getPostalCode().trim())
                .country(request.getCountry().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .location(createPoint(request.getLongitude(), request.getLatitude()))
                .lengthMeters(request.getLengthMeters())
                .widthMeters(request.getWidthMeters())
                .heightMeters(request.getHeightMeters())
                .hourlyPrice(request.getHourlyPrice())
                .dailyPrice(request.getDailyPrice())
                .status(ListingStatus.ACTIVE)
                .supportedVehicleTypes(new HashSet<>(request.getSupportedVehicleTypes()))
                .build();

        applyAvailabilities(parkingSpace, request.getAvailabilities());
        return parkingSpace;
    }

    public void updateEntity(ParkingSpace parkingSpace, UpdateParkingSpaceRequest request) {
        parkingSpace.setTitle(request.getTitle().trim());
        parkingSpace.setDescription(request.getDescription());
        parkingSpace.setAddressLine1(request.getAddressLine1().trim());
        parkingSpace.setAddressLine2(request.getAddressLine2());
        parkingSpace.setCity(request.getCity().trim());
        parkingSpace.setState(request.getState().trim());
        parkingSpace.setPostalCode(request.getPostalCode().trim());
        parkingSpace.setCountry(request.getCountry().trim());
        parkingSpace.setLatitude(request.getLatitude());
        parkingSpace.setLongitude(request.getLongitude());
        parkingSpace.setLocation(createPoint(request.getLongitude(), request.getLatitude()));
        parkingSpace.setLengthMeters(request.getLengthMeters());
        parkingSpace.setWidthMeters(request.getWidthMeters());
        parkingSpace.setHeightMeters(request.getHeightMeters());
        parkingSpace.setHourlyPrice(request.getHourlyPrice());
        parkingSpace.setDailyPrice(request.getDailyPrice());
        parkingSpace.setSupportedVehicleTypes(new HashSet<>(request.getSupportedVehicleTypes()));

        parkingSpace.clearAvailabilities();
        applyAvailabilities(parkingSpace, request.getAvailabilities());
    }

    public ParkingSpaceResponse toResponse(ParkingSpace parkingSpace) {
        List<AvailabilityScheduleResponse> availabilityResponses = parkingSpace.getAvailabilities()
                .stream()
                .map(this::toAvailabilityResponse)
                .toList();

        List<ParkingPhotoResponse> photoResponses = parkingSpace.getPhotos()
                .stream()
                .map(this::toPhotoResponse)
                .toList();

        return ParkingSpaceResponse.builder()
                .id(parkingSpace.getId())
                .ownerId(parkingSpace.getOwner().getId())
                .ownerName(parkingSpace.getOwner().getFullName())
                .title(parkingSpace.getTitle())
                .description(parkingSpace.getDescription())
                .addressLine1(parkingSpace.getAddressLine1())
                .addressLine2(parkingSpace.getAddressLine2())
                .city(parkingSpace.getCity())
                .state(parkingSpace.getState())
                .postalCode(parkingSpace.getPostalCode())
                .country(parkingSpace.getCountry())
                .latitude(parkingSpace.getLatitude())
                .longitude(parkingSpace.getLongitude())
                .lengthMeters(parkingSpace.getLengthMeters())
                .widthMeters(parkingSpace.getWidthMeters())
                .heightMeters(parkingSpace.getHeightMeters())
                .hourlyPrice(parkingSpace.getHourlyPrice())
                .dailyPrice(parkingSpace.getDailyPrice())
                .status(parkingSpace.getStatus())
                .supportedVehicleTypes(new HashSet<>(parkingSpace.getSupportedVehicleTypes()))
                .availabilities(availabilityResponses)
                .photos(photoResponses)
                .createdAt(parkingSpace.getCreatedAt())
                .updatedAt(parkingSpace.getUpdatedAt())
                .build();
    }

    private void applyAvailabilities(ParkingSpace parkingSpace, List<AvailabilityScheduleRequest> requests) {
        for (AvailabilityScheduleRequest req : requests) {
            ParkingAvailability availability = ParkingAvailability.builder()
                    .availableDate(req.getAvailableDate())
                    .dayOfWeek(req.getDayOfWeek() != null
                            ? req.getDayOfWeek()
                            : req.getAvailableDate().getDayOfWeek())
                    .startTime(req.getStartTime())
                    .endTime(req.getEndTime())
                    .available(req.isAvailable())
                    .build();
            parkingSpace.addAvailability(availability);
        }
    }

    private AvailabilityScheduleResponse toAvailabilityResponse(ParkingAvailability availability) {
        return AvailabilityScheduleResponse.builder()
                .id(availability.getId())
                .availableDate(availability.getAvailableDate())
                .dayOfWeek(availability.getDayOfWeek())
                .startTime(availability.getStartTime())
                .endTime(availability.getEndTime())
                .available(availability.isAvailable())
                .build();
    }

    private ParkingPhotoResponse toPhotoResponse(ParkingPhoto photo) {
        return ParkingPhotoResponse.builder()
                .id(photo.getId())
                .photoUrl(photo.getPhotoUrl())
                .primary(photo.isPrimary())
                .displayOrder(photo.getDisplayOrder())
                .build();
    }

    private Point createPoint(BigDecimal longitude, BigDecimal latitude) {
        // PostGIS/JTS uses (x = longitude, y = latitude)
        return geometryFactory.createPoint(new Coordinate(longitude.doubleValue(), latitude.doubleValue()));
    }
}
