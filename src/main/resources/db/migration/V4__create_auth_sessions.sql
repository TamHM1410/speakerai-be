DROP INDEX IF EXISTS idx_auth_sessions_user_id;
DROP INDEX IF EXISTS idx_auth_sessions_refresh_token_hash;
DROP INDEX IF EXISTS idx_auth_sessions_ip_address;
DROP INDEX IF EXISTS idx_auth_sessions_device_type;
DROP INDEX IF EXISTS idx_auth_sessions_revoked_at;

DROP TABLE IF EXISTS auth_sessions CASCADE;

CREATE TABLE auth_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL UNIQUE,
    ip_address VARCHAR(45),
    device_type VARCHAR(100),
    user_agent VARCHAR(500),
    last_ip_address VARCHAR(45),
    revoked_at TIMESTAMP,
    expires_at TIMESTAMP,
    last_used_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_auth_sessions_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_auth_sessions_user_id ON auth_sessions (user_id);
CREATE INDEX idx_auth_sessions_refresh_token_hash ON auth_sessions (refresh_token_hash);
CREATE INDEX idx_auth_sessions_ip_address ON auth_sessions (ip_address);
CREATE INDEX idx_auth_sessions_device_type ON auth_sessions (device_type);
CREATE INDEX idx_auth_sessions_revoked_at ON auth_sessions (revoked_at);
