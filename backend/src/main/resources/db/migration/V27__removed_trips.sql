-- Stage B2: the organizer can delete a trip. A minimal trace stays only when something still needs it:
-- the publication time until the end of that UTC day (daily publication limit) and, when a report or an audit entry
-- concerns the trip, what it was and whose it was. DataRetention removes rows nothing refers to any more.
CREATE TABLE removed_trips (
 trip_id uuid PRIMARY KEY,
 organizer_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 title varchar(200),
 content text,
 published_at timestamptz,
 removed_at timestamptz NOT NULL
);
CREATE INDEX removed_trips_organizer_idx ON removed_trips(organizer_id,published_at);
ALTER TABLE reports ADD COLUMN removed_trip_id uuid REFERENCES removed_trips(trip_id) ON DELETE SET NULL;
ALTER TABLE moderation_actions ADD COLUMN removed_trip_id uuid REFERENCES removed_trips(trip_id) ON DELETE SET NULL;
