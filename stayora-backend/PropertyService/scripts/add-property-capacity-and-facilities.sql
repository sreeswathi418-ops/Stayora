-- Zero counts and an empty facilities list until actual property details are entered.
BEGIN;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS guests_allowed integer NOT NULL DEFAULT 0;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS beds_allowed integer NOT NULL DEFAULT 0;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS bathrooms integer NOT NULL DEFAULT 0;
CREATE TABLE IF NOT EXISTS property_facilities (
    property_id bigint NOT NULL REFERENCES properties(property_id),
    facility_order integer NOT NULL,
    facility varchar(255) NOT NULL,
    PRIMARY KEY (property_id, facility_order)
);
COMMIT;
