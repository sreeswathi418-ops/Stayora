-- Demo gallery photos, shared across properties; preserves existing images.
-- Safe to rerun: skips URLs already attached to a property.
\set ON_ERROR_STOP on
BEGIN;
INSERT INTO property_images (image_id, property_id, url)
SELECT nextval('property_images_seq'), p.property_id, photos.url
FROM properties p
CROSS JOIN (VALUES
    ('https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=1200&q=80'),
    ('https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=1200&q=80'),
    ('https://images.unsplash.com/photo-1556912172-45b7abe8b7e1?auto=format&fit=crop&w=1200&q=80')
) AS photos(url)
WHERE NOT EXISTS (
    SELECT 1 FROM property_images existing
    WHERE existing.property_id = p.property_id AND existing.url = photos.url
);
COMMIT;

SELECT property_id, count(*) AS image_count
FROM property_images GROUP BY property_id ORDER BY property_id;
