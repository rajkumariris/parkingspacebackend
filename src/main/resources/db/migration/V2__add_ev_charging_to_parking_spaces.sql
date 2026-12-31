-- Add EV charging capability columns to parking_spaces
ALTER TABLE parking_spaces
    ADD COLUMN ev_charging_available BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN ev_charger_type VARCHAR(50),
    ADD COLUMN ev_charging_hourly_price NUMERIC(10, 2) NOT NULL DEFAULT 0.00
        CHECK (ev_charging_hourly_price >= 0);

CREATE INDEX idx_parking_spaces_ev_active
    ON parking_spaces (ev_charging_available)
    WHERE status = 'ACTIVE';
