package com.parkingspace.repository;

import java.math.BigDecimal;
import java.util.UUID;

public interface NearbyParkingProjection {

    UUID getId();

    String getTitle();

    String getDescription();

    String getAddressLine1();

    String getCity();

    String getState();

    String getPostalCode();

    BigDecimal getLatitude();

    BigDecimal getLongitude();

    BigDecimal getDistanceKm();

    BigDecimal getHourlyPrice();

    BigDecimal getDailyPrice();

    BigDecimal getEstimatedTotalPrice();

    boolean getEvChargingAvailable();

    String getEvChargerType();

    BigDecimal getEvChargingHourlyPrice();
}
