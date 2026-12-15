-- Run before starting PropertyService. Set actual inventory counts afterwards.
BEGIN;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS availability integer DEFAULT 0;
-- Support databases where the earlier boolean version was already applied.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'properties'
          AND column_name = 'availability' AND data_type = 'boolean'
    ) THEN
        ALTER TABLE properties ALTER COLUMN availability DROP DEFAULT;
        ALTER TABLE properties ALTER COLUMN availability TYPE integer
            USING CASE WHEN availability THEN 1 ELSE 0 END;
    END IF;
END $$;
UPDATE properties SET availability = 0 WHERE availability IS NULL;
ALTER TABLE properties ALTER COLUMN availability SET DEFAULT 0;
ALTER TABLE properties ALTER COLUMN availability SET NOT NULL;
COMMIT;
