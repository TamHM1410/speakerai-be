-- Migration: Add user profile columns with automatic full_name generation
-- Database: PostgreSQL
-- Description: Adds username, first_name, middle_name, last_name, and full_name columns
--              with automatic trigger to update full_name when any name field changes

-- ============================================
-- Step 1: Add Individual Name Columns
-- ============================================

ALTER TABLE users
    ADD COLUMN username VARCHAR(255) NOT NULL UNIQUE;

ALTER TABLE users
    ADD COLUMN dob VARCHAR(50);

ALTER TABLE users
    ADD COLUMN first_name VARCHAR(50);

ALTER TABLE users
    ADD COLUMN middle_name VARCHAR(50);

ALTER TABLE users
    ADD COLUMN last_name VARCHAR(50);

-- ============================================
-- Step 2: Add Full Name Column
-- ============================================

ALTER TABLE users
    ADD COLUMN full_name VARCHAR(255);

-- ============================================
-- Step 3: Create Indexes
-- ============================================

-- Index on username for fast lookups
CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);

-- Index on full_name for filtering/sorting
CREATE INDEX IF NOT EXISTS idx_users_full_name ON users (full_name);

-- ============================================
-- Step 4: Create Function to Generate Full Name
-- ============================================

CREATE OR REPLACE FUNCTION update_full_name()
RETURNS TRIGGER AS $$
BEGIN
    -- Concatenate last_name + middle_name + first_name
    -- Trim whitespace and handle NULL values
    NEW.full_name := TRIM(CONCAT_WS(' ', 
        NULLIF(TRIM(NEW.last_name), ''),
        NULLIF(TRIM(NEW.middle_name), ''),
        NULLIF(TRIM(NEW.first_name), '')
    ));

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ============================================
-- Step 5: Create Trigger
-- ============================================

-- Drop trigger if it exists (for re-running migrations)
DROP TRIGGER IF EXISTS trg_update_full_name ON users;

-- Create trigger that fires on INSERT or UPDATE
CREATE TRIGGER trg_update_full_name
    BEFORE INSERT OR UPDATE ON users
                         FOR EACH ROW
                         EXECUTE FUNCTION update_full_name();

-- ============================================
-- Step 6: Update Existing Records (If Any)
-- ============================================

-- Populate full_name for existing records
UPDATE users
SET first_name = first_name,
    middle_name = middle_name,
    last_name = last_name
WHERE full_name IS NULL
  AND (first_name IS NOT NULL OR middle_name IS NOT NULL OR last_name IS NOT NULL);

-- ============================================
-- Step 7: Create Full Text Search Index
-- ============================================

-- Create full text search index on full_name
CREATE INDEX IF NOT EXISTS idx_users_full_name_fulltext
    ON users USING GIN (to_tsvector('english', COALESCE(full_name, '')));

-- ============================================
-- Optional: Create Search Function
-- ============================================

CREATE OR REPLACE FUNCTION search_users_by_name(search_term TEXT)
RETURNS TABLE (
    id BIGINT,
    username VARCHAR,
    first_name VARCHAR,
    middle_name VARCHAR,
    last_name VARCHAR,
    full_name VARCHAR,
    relevance REAL
) AS $$
BEGIN
RETURN QUERY
SELECT
    u.id,
    u.username,
    u.first_name,
    u.middle_name,
    u.last_name,
    u.full_name,
    ts_rank(to_tsvector('english', COALESCE(u.full_name, '')),
            plainto_tsquery('english', search_term))::REAL as relevance
FROM users u
WHERE to_tsvector('english', COALESCE(u.full_name, '')) @@
    plainto_tsquery('english', search_term)
ORDER BY relevance DESC
    LIMIT 20;
END;
$$ LANGUAGE plpgsql;