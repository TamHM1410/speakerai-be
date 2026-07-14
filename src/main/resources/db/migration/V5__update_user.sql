DROP INDEX IF EXISTS idx_users_status;
DROP INDEX IF EXISTS idx_user_auth_user_id;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS status VARCHAR(50);

UPDATE users
SET status = 'ACTIVE'
WHERE status IS NULL;

ALTER TABLE users
    ALTER COLUMN status SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_users_status ON users (status);



DROP TABLE IF EXISTS user_auth CASCADE;


CREATE TABLE user_auth (
                               id UUID PRIMARY KEY,
                               user_id UUID NOT NULL,
                               failed_attempts INTEGER NOT NULL DEFAULT 0,
                               hash_password TEXT,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_auth_sessions_user
                                   FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_user_auth_user_id ON user_auth (user_id);
