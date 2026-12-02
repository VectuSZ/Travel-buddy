ALTER FUNCTION invalidate_membership_proposal() SET search_path FROM CURRENT;
CREATE FUNCTION invalidate_blocked_voter() RETURNS trigger LANGUAGE plpgsql SET search_path FROM CURRENT AS $$
BEGIN
 IF NEW.status IS DISTINCT FROM OLD.status THEN
  DELETE FROM trip_proposals WHERE revision IN (SELECT revision FROM trip_votes WHERE voter=NEW.id)
   OR trip_id IN (SELECT id FROM trips WHERE organizer_id=NEW.id);
 END IF;
 RETURN NULL;
END $$;
CREATE TRIGGER blocked_voter_proposal AFTER UPDATE OF status ON users
 FOR EACH ROW EXECUTE FUNCTION invalidate_blocked_voter();
