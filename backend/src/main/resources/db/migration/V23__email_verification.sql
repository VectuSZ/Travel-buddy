-- Stage 8A1: e-mail verification tokens share auth_tokens with password reset, separated by purpose.
ALTER TABLE auth_tokens DROP CONSTRAINT auth_tokens_purpose_check;
ALTER TABLE auth_tokens ADD CONSTRAINT auth_tokens_purpose_check CHECK (purpose IN ('PASSWORD_RESET','EMAIL_VERIFY'));
CREATE INDEX auth_tokens_user_purpose ON auth_tokens(user_id, purpose) WHERE consumed_at IS NULL;
