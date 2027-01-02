package com.parkingspace.service.impl;

import com.parkingspace.dto.request.AvailabilityScheduleRequest;
import com.parkingspace.dto.request.CreateParkingSpaceRequest;
import com.parkingspace.dto.request.UpdateListingStatusRequest;
import com.parkingspace.dto.request.UpdateParkingSpaceRequest;
import com.parkingspace.dto.response.PagedResponse;
import com.parkingspace.dto.response.ParkingSpaceResponse;
import com.parkingspace.entity.ParkingSpace;
import com.parkingspace.entity.User;
import com.parkingspace.enums.BookingStatus;
import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.UserRole;
import com.parkingspace.exception.BusinessRuleViolationException;
import com.parkingspace.exception.DuplicateResourceException;
import com.parkingspace.exception.ResourceNotFoundException;
import com.parkingspace.mapper.ParkingSpaceMapper;
import com.parkingspace.repository.BookingRepository;
import com.parkingspace.repository.ParkingSpaceRepository;
import com.parkingspace.repository.UserRepository;
import com.parkingspace.service.ParkingSpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParkingSpaceServiceImpl implements ParkingSpaceService {

    private static final Set<BookingStatus> ACTIVE_BOOKING_STATUSES = Set.of(
            BookingStatus.PENDING,
            BookingStatus.CONFIRMED,
            BookingStatus.ACTIVE);

    private final ParkingSpaceRepository parkingSpaceRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ParkingSpaceMapper parkingSpaceMapper;

    @Override
    @Transactional
    public ParkingSpaceResponse createParkingSpace(UUID ownerId, CreateParkingSpaceRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));

        if (owner.getRole() != UserRole.HOMEOWNER && owner.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only homeowners can register parking spaces");
        }

        validateAvailabilitySchedules(request.getAvailabilities());

        ParkingSpace parkingSpace = parkingSpaceMapper.toEntity(request, owner);
        ParkingSpace saved = parkingSpaceRepository.save(parkingSpace);
        return parkingSpaceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingSpaceResponse getParkingSpaceById(UUID parkingSpaceId) {
        ParkingSpace parkingSpace = findActiveOrInactiveSpace(parkingSpaceId);
        return parkingSpaceMapper.toResponse(parkingSpace);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ParkingSpaceResponse> getMyListings(UUID ownerId, Pageable pageable) {
        Page<ParkingSpace> page = parkingSpaceRepository.findAllByOwnerIdAndStatusNot(
                ownerId,
                ListingStatus.DELETED,
                pageable);

        List<ParkingSpaceResponse> content = page.getContent()
                .stream()
                .map(parkingSpaceMapper::toResponse)
                .toList();

        return PagedResponse.<ParkingSpaceResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional
    public ParkingSpaceResponse updateParkingSpace(UUID parkingSpaceId, UUID ownerId,
            UpdateParkingSpaceRequest request) {
        ParkingSpace parkingSpace = findOwnedParkingSpace(parkingSpaceId, ownerId);
        validateAvailabilitySchedules(request.getAvailabilities());

        parkingSpaceMapper.updateEntity(parkingSpace, request);
        ParkingSpace updated = parkingSpaceRepository.save(parkingSpace);
        return parkingSpaceMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ParkingSpaceResponse updateListingStatus(UUID parkingSpaceId, UUID ownerId,
            UpdateListingStatusRequest request) {
        ParkingSpace parkingSpace = findOwnedParkingSpace(parkingSpaceId, ownerId);

        if (request.getStatus() == ListingStatus.DELETED) {
            throw new BusinessRuleViolationException("Use the DELETE endpoint to remove a parking listing");
        }

        parkingSpace.setStatus(request.getStatus());
        ParkingSpace updated = parkingSpaceRepository.save(parkingSpace);
        return parkingSpaceMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteParkingSpace(UUID parkingSpaceId, UUID ownerId) {
        ParkingSpace parkingSpace = findOwnedParkingSpace(parkingSpaceId, ownerId);

        boolean hasActiveBookings = bookingRepository.existsByParkingSpaceIdAndStatusIn(
                parkingSpaceId,
                ACTIVE_BOOKING_STATUSES);
        if (hasActiveBookings) {
            throw new BusinessRuleViolationException("Cannot delete parking space with active or upcoming bookings");
        }

        parkingSpace.setStatus(ListingStatus.DELETED);
        parkingSpaceRepository.save(parkingSpace);
    }

    private ParkingSpace findActiveOrInactiveSpace(UUID parkingSpaceId) {
        return parkingSpaceRepository.findByIdAndStatusNot(parkingSpaceId, ListingStatus.DELETED)
                .orElseThrow(() -> new ResourceNotFoundException("Parking space not found with id: " + parkingSpaceId));
    }

    private ParkingSpace findOwnedParkingSpace(UUID parkingSpaceId, UUID ownerId) {
        ParkingSpace parkingSpace = findActiveOrInactiveSpace(parkingSpaceId);
        if (!parkingSpace.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You are not authorized to modify this parking space");
        }
        return parkingSpace;
    }

    private void validateAvailabilitySchedules(List<AvailabilityScheduleRequest> schedules) {
        Map<ScheduleKey, List<AvailabilityScheduleRequest>> grouped = schedules.stream()
                .collect(Collectors.groupingBy(s -> new ScheduleKey(
                        s.getAvailableDate(),
                        s.getDayOfWeek() != null ? s.getDayOfWeek() : s.getAvailableDate().getDayOfWeek()
                )));

        for (Map.Entry<ScheduleKey, List<AvailabilityScheduleRequest>> entry : grouped.entrySet()) {
            String scopeLabel = entry.getKey().availableDate() != null
                    ? entry.getKey().availableDate().toString()
                    : entry.getKey().dayOfWeek().name();

            List<AvailabilityScheduleRequest> daySlots = entry.getValue()
                    .stream()
                    .sorted(Comparator.comparing(AvailabilityScheduleRequest::getStartTime))
                    .toList();

            for (int i = 0; i < daySlots.size(); i++) {
                AvailabilityScheduleRequest current = daySlots.get(i);
                if (!current.getStartTime().isBefore(current.getEndTime())) {
                    throw new BusinessRuleViolationException(
                            "Availability start time must be before end time for " + scopeLabel);
                }

                if (i > 0) {
                    AvailabilityScheduleRequest previous = daySlots.get(i - 1);
                    if (current.getStartTime().equals(previous.getStartTime())
                            && current.getEndTime().equals(previous.getEndTime())) {
                        throw new DuplicateResourceException(
                                "Duplicate availability schedule on " + scopeLabel
                                        + " (" + current.getStartTime() + " - " + current.getEndTime() + ")");
                    }
                    if (current.getStartTime().isBefore(previous.getEndTime())) {
                        throw new BusinessRuleViolationException(
                                "Overlapping availability schedules on " + scopeLabel);
                    }
                }
            }
        }
    }

    private record ScheduleKey(LocalDate availableDate, DayOfWeek dayOfWeek) {
    }
}
