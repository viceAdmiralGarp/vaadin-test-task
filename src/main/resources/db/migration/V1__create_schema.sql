CREATE TABLE IF NOT EXISTS app_users (
                                         id           BIGSERIAL    PRIMARY KEY,
                                         name         VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL DEFAULT 'USER'
    CHECK (role IN ('USER', 'ADMIN')),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

ALTER TABLE app_users
    ADD CONSTRAINT uq_app_users_email UNIQUE (email);

CREATE INDEX IF NOT EXISTS idx_app_users_name       ON app_users (name);
CREATE INDEX IF NOT EXISTS idx_app_users_email      ON app_users (email);
CREATE INDEX IF NOT EXISTS idx_app_users_created_at ON app_users (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_app_users_updated_at ON app_users (updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_app_users_role       ON app_users (role);

CREATE OR REPLACE FUNCTION set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_app_users_updated_at
    BEFORE UPDATE ON app_users
                         FOR EACH ROW
                         EXECUTE FUNCTION set_updated_at();