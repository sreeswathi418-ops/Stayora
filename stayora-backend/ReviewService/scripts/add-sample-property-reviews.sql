-- Demo reviews and names, not feedback from verified guests.
BEGIN;
UPDATE reviews
SET description = E'The property was clean and comfortable, with plenty of space to relax.\nThe host shared clear check-in instructions and responded quickly to our questions.\nWe enjoyed our stay and would happily visit again.'
WHERE description = 'Sample rating for development';

WITH samples (reviewer_name, rating, description) AS (
    VALUES
    ('Sofia Bennett', 4.8,
     E'We had a peaceful stay and found the rooms tidy and welcoming.\nThe beds were comfortable, and the kitchen had everything we needed.\nCheck-in was straightforward thanks to the helpful host.'),
    ('Arjun Kapoor', 4.5,
     E'The property worked well for our short break with friends.\nWe appreciated the spacious rooms and the clear directions before arrival.\nA few extra towels would have made the stay even better.'),
    ('Emma Lewis', 4.7,
     E'This was a comfortable base for exploring the area.\nThe host was friendly and answered our questions promptly.\nWe especially enjoyed having a quiet place to unwind in the evenings.')
)
INSERT INTO reviews (review_id, property_id, rating, description, reviewer_name)
SELECT nextval('reviews_seq'), p.property_id, s.rating, s.description, s.reviewer_name
FROM (SELECT DISTINCT property_id FROM reviews) p
CROSS JOIN samples s
WHERE NOT EXISTS (
    SELECT 1 FROM reviews r
    WHERE r.property_id = p.property_id
      AND r.reviewer_name = s.reviewer_name AND r.description = s.description
);
COMMIT;
