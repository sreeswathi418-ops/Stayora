\set ON_ERROR_STOP on
BEGIN;
CREATE TEMP TABLE gallery_choices ON COMMIT DROP AS
WITH photos AS (
 SELECT photo, ordinality AS n FROM unnest(ARRAY[
 'photo-1600596542815-ffad4c1539a9', 'photo-1600210492486-724fe5c67fb0',
 'photo-1600607687920-4e2a09cf159d', 'photo-1600566753086-00f18fb6b3ea',
 'photo-1600047509807-ba8f99d2cdde', 'photo-1600607687939-ce8a6c25118c',
 'photo-1600585154340-be6161a56a0c', 'photo-1600566753190-17f0baa2a6c3',
 'photo-1600607688969-a5bfcd646154', 'photo-1600047509782-20d39509f26d',
 'photo-1600607687644-c7171b42498f', 'photo-1600566752355-35792bedcfea'
 ]) WITH ORDINALITY AS pool(photo, ordinality)
), ranked_properties AS (
 SELECT property_id, row_number() OVER (ORDER BY property_id) - 1 AS position FROM properties
)
SELECT p.property_id, choice.url, choice.slot
FROM ranked_properties p CROSS JOIN LATERAL (
 SELECT 'https://images.unsplash.com/' || photo || '?auto=format&fit=crop&w=1200&q=80' AS url,
 row_number() OVER (ORDER BY mod(n - 1 + p.position * 5, 12)) AS slot
 FROM photos
 WHERE NOT EXISTS (
 SELECT 1 FROM property_images existing WHERE existing.property_id = p.property_id
 AND split_part(existing.url, '?', 1) = 'https://images.unsplash.com/' || photo
 )
 ORDER BY mod(n - 1 + p.position * 5, 12) LIMIT 3
) choice;
WITH legacy AS (
 SELECT image_id, property_id, row_number() OVER (PARTITION BY property_id ORDER BY image_id) AS slot
 FROM property_images WHERE split_part(url, '?', 1) IN (
 'https://images.unsplash.com/photo-1611892440504-42a792e24d32',
 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7',
 'https://images.unsplash.com/photo-1556912172-45b7abe8b7e1'
 )
)
UPDATE property_images target SET url = choice.url
FROM legacy JOIN gallery_choices choice USING (property_id, slot)
WHERE target.image_id = legacy.image_id;
COMMIT;
SELECT property_id, count(*) AS image_count,
 count(DISTINCT split_part(url, '?', 1)) AS distinct_photos
FROM property_images GROUP BY property_id ORDER BY property_id;
