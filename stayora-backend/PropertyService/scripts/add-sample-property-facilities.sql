-- Sample capacity and amenities for existing demo properties.
BEGIN;
UPDATE properties
SET guests_allowed = 2 + (property_id % 2)::integer,
    beds_allowed = 2 + (property_id % 2)::integer,
    bathrooms = 2 + (property_id % 2)::integer;

-- Append sample facilities without replacing existing entries or adding duplicates.
WITH samples AS (
    SELECT p.property_id, s.position, s.facility
    FROM properties p
    CROSS JOIN LATERAL (VALUES
        (0, CASE WHEN p.property_id % 2 = 0 THEN 'Beach view' ELSE 'Garden view' END),
        (1, 'Free breakfast'),
        (2, 'Free Wi-Fi'),
        (3, 'Free parking')
    ) AS s(position, facility)
), missing AS (
    SELECT s.* FROM samples s
    WHERE NOT EXISTS (
        SELECT 1 FROM property_facilities f
        WHERE f.property_id = s.property_id AND f.facility = s.facility
    )
)
INSERT INTO property_facilities (property_id, facility_order, facility)
SELECT m.property_id,
       (COALESCE((SELECT MAX(f.facility_order) FROM property_facilities f
                  WHERE f.property_id = m.property_id), -1)
        + ROW_NUMBER() OVER (PARTITION BY m.property_id ORDER BY m.position))::integer,
       m.facility
FROM missing m;
COMMIT;
