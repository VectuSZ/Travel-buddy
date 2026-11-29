ALTER TABLE trips DROP CONSTRAINT trips_target_people_check,
 ADD CHECK (target_people >= 2);
-- Preserve existing quotes until the organizer supplies a positive replacement.
CREATE FUNCTION enforce_positive_trip_budget() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF (NEW.budget_min <= 0 AND (TG_OP='INSERT' OR NEW.budget_min IS DISTINCT FROM OLD.budget_min))
 OR (NEW.budget_max <= 0 AND (TG_OP='INSERT' OR NEW.budget_max IS DISTINCT FROM OLD.budget_max)) THEN
  RAISE EXCEPTION 'Budget must be positive' USING ERRCODE='23514';
 END IF;
 RETURN NEW;
END $$;
CREATE TRIGGER positive_trip_budget BEFORE INSERT OR UPDATE OF budget_min,budget_max ON trips
 FOR EACH ROW EXECUTE FUNCTION enforce_positive_trip_budget();
