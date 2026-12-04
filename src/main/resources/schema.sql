-- Existing UC16 tables are retained; this script also provisions a fresh schema.
CREATE TABLE IF NOT EXISTS quantity_measurement_history (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    operation VARCHAR(32) NOT NULL,
    measurement_value DOUBLE PRECISION NOT NULL,
    unit_name VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL
);
