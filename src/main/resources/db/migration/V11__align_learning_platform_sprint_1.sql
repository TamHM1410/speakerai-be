-- Sprint 1 is additive/non-destructive because V9/V10 may already be applied in shared environments.
-- Legacy roadmap and aggregate-progress tables are intentionally left untouched and unused by Sprint 1 code.

UPDATE lesson_activities
SET active = FALSE, updated_at = now()
WHERE activity_type NOT IN ('THEORY', 'MULTIPLE_CHOICE', 'SPEAKING')
  AND active = TRUE;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'ck_lesson_activities_sprint1_type'
    ) THEN
        ALTER TABLE lesson_activities
            ADD CONSTRAINT ck_lesson_activities_sprint1_type
            CHECK (NOT active OR activity_type IN ('THEORY', 'MULTIPLE_CHOICE', 'SPEAKING'));
    END IF;
END $$;

INSERT INTO lesson_activities(
    id, lesson_id, activity_type, title, instruction, content,
    order_index, required, passing_score, estimated_seconds, active
)
VALUES (
    '60000000-0000-0000-0000-000000000004',
    '50000000-0000-0000-0000-000000000001',
    'SPEAKING',
    'Introduce yourself',
    'Read the sentence aloud.',
    '{"referenceText":"Hello, my name is Tam.","audioUrl":"/audio/introduce-yourself.mp3","evaluationCriteria":["PRONUNCIATION","FLUENCY","COMPLETENESS"]}'::jsonb,
    3, TRUE, 70, 180, TRUE
)
ON CONFLICT (id) DO NOTHING;

CREATE INDEX IF NOT EXISTS idx_user_activity_progress_user
    ON user_activity_progress(user_id, updated_at DESC);
