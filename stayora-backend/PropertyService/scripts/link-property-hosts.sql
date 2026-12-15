-- Run with psql connected to stayora_property; both databases must be on the same server.
\set ON_ERROR_STOP on

\connect stayora_user
BEGIN;
CREATE TEMP TABLE imported_hosts (host_id bigint PRIMARY KEY, host_name varchar(255));
INSERT INTO imported_hosts VALUES
    (3, 'Aarav Sharma'), (4, 'Meera Patel'), (5, 'Rohan Verma'),
    (6, 'Ananya Rao'), (7, 'Vikram Singh'), (8, 'Priya Nair'),
    (9, 'Arjun Mehta'), (10, 'Kavya Reddy'), (11, 'Rahul Kapoor'),
    (12, 'Ishita Das');

LOCK TABLE users IN EXCLUSIVE MODE;
-- Reject conflicting identities rather than overwriting existing accounts.
DO $$ BEGIN
    IF EXISTS (
        SELECT 1 FROM imported_hosts h JOIN users u ON u.user_id = h.host_id
        WHERE u.name <> h.host_name OR u.role <> 'HOST'
    ) THEN
        RAISE EXCEPTION 'An imported host ID already belongs to another user';
    END IF;
END $$;

-- Placeholder emails and an invalid password hash keep these imported accounts
-- unusable for login until real contact details and a password are supplied.
INSERT INTO users (user_id, name, email, contact, password, role)
SELECT host_id, host_name, 'host-' || host_id || '@gmail.com', '', '!', 'HOST'
FROM imported_hosts
ON CONFLICT (user_id) DO NOTHING;

-- Hibernate allocates IDs in blocks of 50; keep future IDs above imported users.
SELECT setval('users_seq', GREATEST(
    (SELECT last_value FROM users_seq), (SELECT MAX(user_id) + 50 FROM users)
), false);
DROP TABLE imported_hosts;
COMMIT;

\connect stayora_property
BEGIN;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS host_id bigint;
UPDATE properties p SET host_id = s.host_id FROM property s
WHERE s.property_id = p.property_id;
ALTER TABLE properties ALTER COLUMN host_id SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_properties_host_id ON properties (host_id);
COMMIT;
