ALTER TABLE trips ADD COLUMN photos uuid[] NOT NULL DEFAULT '{}' CHECK(cardinality(photos)<=5);
ALTER TABLE traveler_profiles ADD COLUMN photo uuid;
CREATE TABLE photo_namespace (singleton boolean PRIMARY KEY CHECK(singleton), id uuid NOT NULL);
INSERT INTO photo_namespace VALUES(true,gen_random_uuid());
