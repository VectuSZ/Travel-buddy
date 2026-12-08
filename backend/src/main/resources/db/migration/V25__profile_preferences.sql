-- Stage 8B (part 1): optional profile preferences with per-field visibility.
-- Codes are validated by the API (profiles.Preferences); labels live in frontend i18n.
ALTER TABLE traveler_profiles
 ADD COLUMN preferences JSONB NOT NULL DEFAULT '{}' CHECK (jsonb_typeof(preferences) = 'object'),
 ADD COLUMN public_preferences TEXT[] NOT NULL DEFAULT '{}' CHECK (cardinality(public_preferences) <= 16);
