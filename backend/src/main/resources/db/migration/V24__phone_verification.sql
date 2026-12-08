-- Stage 8A2: optional phone verification. The number is stored only as a keyed HMAC plus its last two digits.
CREATE TABLE phone_verifications (
 user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
 pending_hmac BYTEA,
 pending_last2 CHAR(2),
 code_hash BYTEA,
 attempts SMALLINT NOT NULL DEFAULT 0 CHECK (attempts >= 0),
 expires_at TIMESTAMPTZ,
 verified_hmac BYTEA,
 verified_last2 CHAR(2),
 verified_at TIMESTAMPTZ,
 updated_at TIMESTAMPTZ NOT NULL,
 CHECK ((pending_hmac IS NULL) = (code_hash IS NULL) AND (code_hash IS NULL) = (expires_at IS NULL)),
 CHECK ((verified_hmac IS NULL) = (verified_at IS NULL))
);
CREATE UNIQUE INDEX phone_verifications_number ON phone_verifications(verified_hmac) WHERE verified_hmac IS NOT NULL;
CREATE INDEX phone_verifications_expiry ON phone_verifications(expires_at) WHERE expires_at IS NOT NULL;
