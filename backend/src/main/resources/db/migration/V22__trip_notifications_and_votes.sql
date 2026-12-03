CREATE TABLE trip_vote_history (
 revision uuid NOT NULL,
 trip_id uuid NOT NULL REFERENCES trips ON DELETE CASCADE,
 voter uuid NOT NULL REFERENCES users ON DELETE CASCADE,
 decision text NOT NULL CHECK (decision IN ('approve','decline')),
 decided_at timestamptz,
 PRIMARY KEY (revision,voter)
);
INSERT INTO trip_vote_history(revision,trip_id,voter,decision)
 SELECT v.revision,p.trip_id,v.voter,'approve'
 FROM trip_votes v JOIN trip_proposals p USING(revision) WHERE approved;

CREATE TABLE notifications (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 recipient uuid NOT NULL REFERENCES users ON DELETE CASCADE,
 trip_id uuid NOT NULL REFERENCES trips ON DELETE CASCADE,
 event_key uuid NOT NULL,
 kind text NOT NULL,
 created_at timestamptz NOT NULL DEFAULT now(),
 read_at timestamptz,
 UNIQUE(recipient,event_key,kind)
);
CREATE INDEX notifications_inbox ON notifications(recipient,id DESC);
ALTER TABLE trip_proposals ADD COLUMN outcome text NOT NULL DEFAULT 'invalidated';

-- All removal paths, including membership and retention triggers, use this hook.
CREATE FUNCTION notify_trip_proposal() RETURNS trigger LANGUAGE plpgsql SET search_path FROM CURRENT AS $$
DECLARE
 event_kind text;
 trip uuid;
 revision_id uuid;
BEGIN
 IF TG_OP='INSERT' THEN
  event_kind:='proposed'; trip:=NEW.trip_id; revision_id:=NEW.revision;
 ELSE
  event_kind:=OLD.outcome; trip:=OLD.trip_id; revision_id:=OLD.revision;
 END IF;
 INSERT INTO notifications(recipient,trip_id,event_key,kind)
 SELECT audience.id,trip,revision_id,event_kind FROM (
  SELECT organizer_id AS id FROM trips WHERE id=trip AND event_kind<>'proposed'
  UNION
  SELECT applicant_id FROM applications WHERE trip_id=trip AND status='ACCEPTED'
 ) audience JOIN users u ON u.id=audience.id
 WHERE u.status='ACTIVE' AND EXISTS (SELECT 1 FROM trips WHERE id=trip)
 ON CONFLICT DO NOTHING;
 RETURN NULL;
END $$;
CREATE TRIGGER notify_proposal AFTER INSERT OR DELETE ON trip_proposals
 FOR EACH ROW EXECUTE FUNCTION notify_trip_proposal();
