-- Etap 6, uwaga 9: blokada konta konczy jego udzial w wyprawach (status REMOVED).
-- REMOVED nie zajmuje miejsca, nie glosuje i nie daje dostepu do kontaktow.
-- Po odblokowaniu udzial nie wraca; retry_allowed pozwala zglosic sie ponownie.
ALTER TABLE applications DROP CONSTRAINT applications_status_check;
ALTER TABLE applications ADD CONSTRAINT applications_status_check
 CHECK (status IN ('PENDING','ACCEPTED','REJECTED','WITHDRAWN','REMOVED'));
ALTER TABLE applications DROP CONSTRAINT applications_check;
ALTER TABLE applications ADD CONSTRAINT applications_retry_check
 CHECK (NOT retry_allowed OR status IN ('WITHDRAWN','REMOVED'));
