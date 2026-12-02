CREATE TABLE trip_proposals (
 trip_id uuid PRIMARY KEY REFERENCES trips ON DELETE CASCADE,
 revision uuid UNIQUE NOT NULL,
 base_version integer NOT NULL,
 changes text NOT NULL,
 photos uuid[] NOT NULL
);
CREATE TABLE trip_votes (
 revision uuid REFERENCES trip_proposals(revision) ON DELETE CASCADE,
 voter uuid REFERENCES users ON DELETE CASCADE,
 approved boolean NOT NULL DEFAULT false,
 PRIMARY KEY(revision,voter)
);
CREATE FUNCTION invalidate_membership_proposal() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF OLD.status='ACCEPTED' THEN
  IF TG_OP='DELETE' OR NEW.status <> OLD.status THEN
   DELETE FROM trip_proposals WHERE trip_id=OLD.trip_id;
  END IF;
 END IF;
 RETURN NULL;
END $$;
CREATE TRIGGER membership_proposal AFTER UPDATE OR DELETE ON applications
 FOR EACH ROW EXECUTE FUNCTION invalidate_membership_proposal();
