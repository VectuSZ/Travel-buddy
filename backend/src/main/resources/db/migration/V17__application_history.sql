ALTER TABLE trips ADD COLUMN received_application boolean NOT NULL DEFAULT false;
UPDATE trips t SET received_application=true WHERE first_accepted_at IS NOT NULL
 OR EXISTS(SELECT 1 FROM applications a WHERE a.trip_id=t.id);
