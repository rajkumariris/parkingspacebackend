-- Add optional specific date to parking_availability for date-based or recurring weekly schedules
ALTER TABLE parking_availability
    ADD COLUMN available_date DATE;

CREATE INDEX idx_parking_availability_space_date
    ON parking_availability (parking_space_id, available_date);
