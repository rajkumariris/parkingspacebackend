package com.parkingspace.entity;

import com.parkingspace.enums.ListingStatus;
import com.parkingspace.enums.VehicleType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "parking_spaces")
public class ParkingSpace extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "address_line1", nullable = false, length = 255)
    private String addressLine1;

    @Column(name = "address_line2", length = 255)
    private String addressLine2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(nullable = false, columnDefinition = "geography(Point, 4326)")
    private Point location;

    @Column(name = "length_meters", nullable = false, precision = 6, scale = 2)
    private BigDecimal lengthMeters;

    @Column(name = "width_meters", nullable = false, precision = 6, scale = 2)
    private BigDecimal widthMeters;

    @Column(name = "height_meters", nullable = false, precision = 6, scale = 2)
    private BigDecimal heightMeters;

    @Column(name = "hourly_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyPrice;

    @Column(name = "daily_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyPrice;

    @Builder.Default
    @Column(name = "ev_charging_available", nullable = false)
    private boolean evChargingAvailable = false;

    @Column(name = "ev_charger_type", length = 50)
    private String evChargerType;

    @Builder.Default
    @Column(name = "ev_charging_hourly_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal evChargingHourlyPrice = BigDecimal.ZERO;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ListingStatus status = ListingStatus.ACTIVE;

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "parking_space_vehicle_types",
            joinColumns = @JoinColumn(name = "parking_space_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private Set<VehicleType> supportedVehicleTypes = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "parkingSpace", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParkingAvailability> availabilities = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "parkingSpace", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<ParkingPhoto> photos = new ArrayList<>();

    public void addAvailability(ParkingAvailability availability) {
        availabilities.add(availability);
        availability.setParkingSpace(this);
    }

    public void clearAvailabilities() {
        availabilities.forEach(a -> a.setParkingSpace(null));
        availabilities.clear();
    }

    public void addPhoto(ParkingPhoto photo) {
        photos.add(photo);
        photo.setParkingSpace(this);
    }
}
