-- Align the existing deterministic V10/V11 English seed with the generic learning contract.
-- This migration preserves UUIDs and legacy tables. Guards avoid violating unique constraints
-- if a development database already contains one of the target business codes.

UPDATE learning_domains
SET name = 'Languages',
    description = 'Language learning courses',
    active = TRUE,
    updated_at = now()
WHERE code = 'LANGUAGE';

UPDATE categories category
SET code = 'ENGLISH',
    name = 'English',
    description = 'English language learning',
    active = TRUE,
    updated_at = now()
WHERE category.id = '20000000-0000-0000-0000-000000000001'
  AND category.code = 'ENGLISH_COMMUNICATION'
  AND NOT EXISTS (
      SELECT 1
      FROM categories existing
      WHERE existing.domain_id = category.domain_id
        AND existing.code = 'ENGLISH'
        AND existing.id <> category.id
  );

UPDATE categories
SET name = 'English',
    description = 'English language learning',
    active = TRUE,
    updated_at = now()
WHERE domain_id = '10000000-0000-0000-0000-000000000001'
  AND code = 'ENGLISH';

UPDATE courses course
SET code = 'ENGLISH_COMMUNICATION_A1',
    name = 'English Communication A1',
    description = 'Beginner English communication through introductions and greetings',
    level = 'BEGINNER',
    language_code = 'en',
    status = 'PUBLISHED',
    published_at = COALESCE(course.published_at, now()),
    updated_at = now()
WHERE course.id = '30000000-0000-0000-0000-000000000001'
  AND course.code = 'ENGLISH_A1'
  AND NOT EXISTS (
      SELECT 1
      FROM courses existing
      WHERE existing.code = 'ENGLISH_COMMUNICATION_A1'
        AND existing.id <> course.id
  );

UPDATE courses
SET category_id = COALESCE(
        (
            SELECT category.id
            FROM categories category
            WHERE category.domain_id = '10000000-0000-0000-0000-000000000001'
              AND category.code = 'ENGLISH'
            ORDER BY category.id
            LIMIT 1
        ),
        category_id
    ),
    updated_at = now()
WHERE id = '30000000-0000-0000-0000-000000000001';

UPDATE course_modules module
SET code = 'INTRODUCTIONS',
    name = 'Introductions',
    description = 'Introduce yourself and greet other people',
    active = TRUE,
    updated_at = now()
WHERE module.id = '40000000-0000-0000-0000-000000000001'
  AND module.code = 'GREETINGS'
  AND NOT EXISTS (
      SELECT 1
      FROM course_modules existing
      WHERE existing.course_id = module.course_id
        AND existing.code = 'INTRODUCTIONS'
        AND existing.id <> module.id
  );

UPDATE lessons lesson
SET code = 'GREETING_PEOPLE',
    name = 'Greeting People',
    description = 'Learn a greeting, recognize it, and say it aloud',
    lesson_type = 'MIXED',
    active = TRUE,
    updated_at = now()
WHERE lesson.id = '50000000-0000-0000-0000-000000000001'
  AND lesson.code = 'INTRODUCE_YOURSELF'
  AND NOT EXISTS (
      SELECT 1
      FROM lessons existing
      WHERE existing.module_id = lesson.module_id
        AND existing.code = 'GREETING_PEOPLE'
        AND existing.id <> lesson.id
  );

UPDATE lesson_activities
SET activity_type = 'THEORY',
    title = 'Greeting people',
    instruction = 'Read the short explanation.',
    content = '{"body":"Hello is a common greeting. You can say Nice to meet you when you meet someone for the first time."}'::jsonb,
    order_index = 1,
    active = TRUE,
    updated_at = now()
WHERE id = '60000000-0000-0000-0000-000000000001';

UPDATE lesson_activities
SET activity_type = 'MULTIPLE_CHOICE',
    title = 'Choose the greeting',
    instruction = 'Choose the sentence that is a greeting.',
    content = '{"question":"Which sentence is a greeting?","options":[{"id":"A","text":"Hello"},{"id":"B","text":"Goodbye"}],"correctOptionId":"A","correctAnswer":"Hello"}'::jsonb,
    order_index = 2,
    active = TRUE,
    updated_at = now()
WHERE id = '60000000-0000-0000-0000-000000000002';

UPDATE lesson_activities
SET activity_type = 'SPEAKING',
    title = 'Greet someone',
    instruction = 'Read the sentence aloud.',
    content = '{"referenceText":"Hello! Nice to meet you.","audioUrl":"/audio/introduce-yourself.mp3","evaluationCriteria":["PRONUNCIATION","FLUENCY","COMPLETENESS"]}'::jsonb,
    order_index = 3,
    active = TRUE,
    updated_at = now()
WHERE id = '60000000-0000-0000-0000-000000000004';
