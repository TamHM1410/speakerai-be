CREATE INDEX IF NOT EXISTS idx_enrollments_user_updated ON course_enrollments(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_activity_progress_user_updated ON user_activity_progress(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_lesson_progress_user_updated ON user_lesson_progress(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_module_progress_user_updated ON user_module_progress(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_course_progress_user_updated ON user_course_progress(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_roadmap_progress_user_updated ON user_roadmap_progress(user_id, updated_at DESC);

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname='ck_activity_progress_score') THEN
        ALTER TABLE user_activity_progress ADD CONSTRAINT ck_activity_progress_score
            CHECK (latest_score IS NULL OR latest_score BETWEEN 0 AND 100);
    END IF;
END $$;
