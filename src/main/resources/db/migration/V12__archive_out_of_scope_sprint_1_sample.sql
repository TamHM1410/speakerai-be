-- Preserve the legacy V10 row but keep the Sprint 1 published catalog limited to one English course.
UPDATE courses
SET status = 'ARCHIVED', updated_at = now()
WHERE code = 'SPRING_BOOT_BASIC'
  AND status = 'PUBLISHED';
