-- Fictional sample street addresses for demo listings, not verified locations.
BEGIN;
UPDATE properties p
SET address = s.street || ', ' || initcap(p.city) || ', ' || s.region || ', ' || initcap(p.country)
FROM (VALUES
    (2, '24 Ocean Breeze Lane, Cottage 2', 'California'),
    (3, '118 Hudson View Street, Loft 5B', 'New York'),
    (4, '36 Alpine Ridge Road, Cabin 4', 'Colorado'),
    (5, '18 Via del Vigneto, Villa 3', 'Tuscany'),
    (6, '72 Cedar Grove Trail, Treehouse 6', 'Oregon'),
    (7, '45 Avenida Brisa del Mar, Villa 7', 'Quintana Roo'),
    (8, '29 Pine Shore Drive, Cabin 8', 'California'),
    (9, '210 Sunset Garden Avenue, Penthouse 12', 'California'),
    (10, '14 Chemin des Cimes, Chalet 10', 'Valais'),
    (11, '8 Acacia Plains Track, Lodge 11', 'Mara Region'),
    (12, '63 Canal Garden Lane, House 12', 'North Holland'),
    (13, '3 Palm Lagoon Road, Island Villa 13', 'Western Division'),
    (14, '22 Willow Meadow Lane, Cottage 14', 'Gloucestershire'),
    (15, '84 Beacon Garden Street, Apartment 2', 'Massachusetts'),
    (16, '17 Jalan Taman Laut, Bungalow 16', 'Bali Province'),
    (17, '41 Evergreen Summit Road, Cabin 17', 'Alberta'),
    (18, '156 Coral Breeze Avenue, Apartment 4A', 'Florida'),
    (19, '28 Soi Tropical Garden, Villa 19', 'Phuket Province'),
    (20, '6 Heather Glen Road, Castle Lodge 20', 'Scotland'),
    (21, '32 Desert Palm Street, Villa 21', 'Dubai Emirate'),
    (22, '55 Whispering Pine Trail, Cabin 22', 'Northern Rockies'),
    (23, '19 Aegean Breeze Lane, Villa 23', 'South Aegean'),
    (24, '12 Bosque Verde Trail, Treehouse 24', 'Puntarenas Province'),
    (25, '47 Magnolia Garden Street, Cottage 25', 'South Carolina'),
    (26, '2-14-6 Sakura Garden Street, Apartment 301', 'Tokyo Metropolis'),
    (27, '38 Silver Lake Road, Cabin 27', 'Lakes Region'),
    (28, '7 Coral Lagoon Walk, Villa 28', 'Kaafu Atoll'),
    (29, '62 Snowberry Ridge Drive, Chalet 29', 'Colorado'),
    (30, '21 Playa Serena Lane, Beach House 30', 'Guanacaste Province'),
    (31, '27 Via della Brezza, Villa 31', 'Campania'),
    (32, '42 Via del Giardino, Loft 4B', 'Lombardy'),
    (33, '16 Via del Cortile, Apartment 2A', 'Lazio'),
    (34, '9 Calle della Laguna, Apartment 3', 'Veneto'),
    (35, '34 Thistle Garden Close, Apartment 2', 'Scotland'),
    (36, '15 Willow Bank Lane, Cottage 36', 'Cumbria'),
    (37, '76 Rosewood Garden Road, Apartment 1B', 'Greater London')
) AS s(property_id, street, region)
WHERE p.property_id = s.property_id;
COMMIT;
