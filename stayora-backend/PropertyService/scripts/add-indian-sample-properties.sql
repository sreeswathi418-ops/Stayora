-- Adds 10 demo properties in India with public Unsplash gallery images.
-- Addresses and listings are fictional demo data. Safe to rerun: existing IDs
-- and property/image URL pairs are preserved.
\set ON_ERROR_STOP on
BEGIN;

INSERT INTO properties (
    property_id, address, city, host_id, host_name, price, property_name,
    country, description, availability, guests_allowed, beds_allowed, bathrooms
) VALUES
    (38, 'Demo address, BAGA, GOA, INDIA', 'GOA', 3, 'Aarav Sharma', 6800,
     'Baga Beachside Villa', 'INDIA', 'Demo listing near the beaches of North Goa.', 4, 4, 2, 2),
    (39, 'Demo address, CANDOLIM, GOA, INDIA', 'GOA', 4, 'Meera Patel', 5200,
     'Candolim Garden Retreat', 'INDIA', 'Demo garden stay in coastal Goa.', 3, 3, 2, 1),
    (40, 'Demo address, JAIPUR, RAJASTHAN, INDIA', 'JAIPUR', 5, 'Rohan Verma', 7400,
     'Pink City Haveli', 'INDIA', 'Demo heritage-style home in Jaipur.', 5, 5, 3, 2),
    (41, 'Demo address, UDAIPUR, RAJASTHAN, INDIA', 'UDAIPUR', 6, 'Ananya Rao', 8900,
     'Lake Pichola View House', 'INDIA', 'Demo lakeside stay in Udaipur.', 3, 4, 2, 2),
    (42, 'Demo address, MUNNAR, KERALA, INDIA', 'MUNNAR', 7, 'Vikram Singh', 6100,
     'Munnar Tea Garden Cottage', 'INDIA', 'Demo cottage surrounded by tea gardens.', 4, 4, 2, 2),
    (43, 'Demo address, ALLEPPEY, KERALA, INDIA', 'ALLEPPEY', 8, 'Priya Nair', 9600,
     'Alleppey Backwater Villa', 'INDIA', 'Demo waterfront home in the Kerala backwaters.', 2, 4, 2, 2),
    (44, 'Demo address, SHIMLA, HIMACHAL PRADESH, INDIA', 'SHIMLA', 9, 'Arjun Mehta', 5700,
     'Shimla Pinewood Chalet', 'INDIA', 'Demo mountain chalet near Shimla.', 3, 4, 2, 1),
    (45, 'Demo address, MANALI, HIMACHAL PRADESH, INDIA', 'MANALI', 10, 'Kavya Reddy', 7200,
     'Manali Snowline Cabin', 'INDIA', 'Demo cabin with views of the surrounding mountains.', 4, 5, 3, 2),
    (46, 'Demo address, RISHIKESH, UTTARAKHAND, INDIA', 'RISHIKESH', 11, 'Rahul Kapoor', 4800,
     'Rishikesh Riverside Stay', 'INDIA', 'Demo riverside stay in Rishikesh.', 3, 3, 2, 1),
    (47, 'Demo address, VARKALA, KERALA, INDIA', 'VARKALA', 12, 'Ishita Das', 6500,
     'Varkala Cliffside Home', 'INDIA', 'Demo coastal home near the cliffs of Varkala.', 3, 4, 2, 2)
ON CONFLICT (property_id) DO NOTHING;

INSERT INTO property_images (image_id, property_id, url)
SELECT nextval('property_images_seq'), p.property_id, images.url
FROM (VALUES
    (38, 'https://images.unsplash.com/photo-1613490493576-7fde63acd811?auto=format&fit=crop&w=1200&q=80'),
    (39, 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=80'),
    (40, 'https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1200&q=80'),
    (41, 'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80'),
    (42, 'https://images.unsplash.com/photo-1600566753086-00f18fb6b3ea?auto=format&fit=crop&w=1200&q=80'),
    (43, 'https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=1200&q=80'),
    (44, 'https://images.unsplash.com/photo-1600047509807-ba8f99d2cdde?auto=format&fit=crop&w=1200&q=80'),
    (45, 'https://images.unsplash.com/photo-1600607687644-c7171b42498f?auto=format&fit=crop&w=1200&q=80'),
    (46, 'https://images.unsplash.com/photo-1600566753190-17f0baa2a6c3?auto=format&fit=crop&w=1200&q=80'),
    (47, 'https://images.unsplash.com/photo-1600607688969-a5bfcd646154?auto=format&fit=crop&w=1200&q=80')
) AS images(property_id, url)
JOIN properties p ON p.property_id = images.property_id
WHERE NOT EXISTS (
    SELECT 1 FROM property_images existing
    WHERE existing.property_id = images.property_id AND existing.url = images.url
);

COMMIT;

SELECT p.property_id, p.property_name, p.city, count(i.image_id) AS image_count
FROM properties p
LEFT JOIN property_images i ON i.property_id = p.property_id
WHERE p.property_id BETWEEN 38 AND 47
GROUP BY p.property_id, p.property_name, p.city
ORDER BY p.property_id;
