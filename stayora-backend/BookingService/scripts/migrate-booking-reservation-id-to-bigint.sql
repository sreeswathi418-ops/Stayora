-- Run against stayora_booking before starting the updated BookingService.
-- This must be paired with PropertyService/scripts/
-- migrate-availability-reservation-id-to-bigint.sql so existing IDs continue
-- to refer to the same reservation in both databases.
BEGIN;
DO $$
DECLARE
    id_type text;
BEGIN
    SELECT data_type
      INTO id_type
      FROM information_schema.columns
     WHERE table_schema = current_schema()
       AND table_name = 'bookings'
       AND column_name = 'availability_reservation_id';

    IF id_type IS NULL THEN
        RAISE NOTICE 'bookings.availability_reservation_id not found; nothing to migrate';
        RETURN;
    END IF;

    IF id_type = 'uuid' THEN
        ALTER TABLE bookings
            ALTER COLUMN availability_reservation_id TYPE bigint
            USING (('x' || substr(replace(availability_reservation_id::text, '-', ''), 1, 15))::bit(60)::bigint);
    END IF;
END $$;
COMMIT;
