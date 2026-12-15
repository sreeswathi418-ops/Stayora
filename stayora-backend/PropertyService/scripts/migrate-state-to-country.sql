-- Run once against stayora_property before starting the updated PropertyService.
BEGIN;

UPDATE properties SET country = state;
ALTER TABLE properties DROP COLUMN state;

-- Keep the original import table consistent with the application table.
ALTER TABLE property RENAME COLUMN state_name TO country;

COMMIT;
