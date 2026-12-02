ALTER TABLE applications ADD COLUMN retry_allowed boolean NOT NULL DEFAULT false;
UPDATE applications SET retry_allowed = true WHERE status = 'WITHDRAWN' AND decided_at IS NULL;
ALTER TABLE applications DROP CONSTRAINT applications_trip_id_applicant_id_key;
CREATE UNIQUE INDEX applications_blocking_attempt ON applications(trip_id, applicant_id) WHERE NOT retry_allowed;
ALTER TABLE applications ADD CHECK (NOT retry_allowed OR status = 'WITHDRAWN');
ALTER TABLE applications ADD COLUMN group_consent boolean NOT NULL DEFAULT false;
ALTER TABLE trips ADD COLUMN organizer_group_consent boolean NOT NULL DEFAULT false;
