-- Sample names for existing demo reviews; these are not verified author identities.
BEGIN;
ALTER TABLE reviews ADD COLUMN IF NOT EXISTS reviewer_name varchar(255);
UPDATE reviews
SET reviewer_name = (ARRAY[
    'Ananya Rao', 'James Wilson', 'Sofia Rossi', 'Arjun Sharma',
    'Emma Thompson', 'Luca Moretti', 'Priya Patel', 'Daniel Brown',
    'Olivia Martin', 'Rohan Mehta', 'Isabella Romano', 'Amelia Clarke'
])[(MOD(review_id, 12) + 1)::integer]
WHERE reviewer_name IS NULL OR btrim(reviewer_name) = '';
ALTER TABLE reviews ALTER COLUMN reviewer_name SET NOT NULL;
COMMIT;
