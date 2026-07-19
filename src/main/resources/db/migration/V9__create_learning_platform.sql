CREATE TABLE IF NOT EXISTS learning_domains (
    id UUID PRIMARY KEY, code VARCHAR(80) NOT NULL UNIQUE, name VARCHAR(255) NOT NULL,
    description TEXT, icon_url TEXT, order_index INT NOT NULL DEFAULT 0, active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS categories (
    id UUID PRIMARY KEY, domain_id UUID NOT NULL REFERENCES learning_domains(id), parent_id UUID REFERENCES categories(id),
    code VARCHAR(80) NOT NULL, name VARCHAR(255) NOT NULL, description TEXT, order_index INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(domain_id, code)
);
CREATE TABLE IF NOT EXISTS courses (
    id UUID PRIMARY KEY, category_id UUID NOT NULL REFERENCES categories(id), code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL, description TEXT, level VARCHAR(30) NOT NULL, language_code VARCHAR(10), thumbnail_url TEXT,
    estimated_minutes INT NOT NULL DEFAULT 0 CHECK (estimated_minutes >= 0), status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS roadmaps (
    id UUID PRIMARY KEY, category_id UUID NOT NULL REFERENCES categories(id), code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL, description TEXT, level VARCHAR(30) NOT NULL, thumbnail_url TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS roadmap_courses (
    id UUID PRIMARY KEY, roadmap_id UUID NOT NULL REFERENCES roadmaps(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id), order_index INT NOT NULL, required BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(roadmap_id, course_id), UNIQUE(roadmap_id, order_index)
);
CREATE TABLE IF NOT EXISTS course_modules (
    id UUID PRIMARY KEY, course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE, code VARCHAR(80) NOT NULL,
    name VARCHAR(255) NOT NULL, description TEXT, order_index INT NOT NULL, estimated_minutes INT NOT NULL DEFAULT 0 CHECK (estimated_minutes >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(course_id, code), UNIQUE(course_id, order_index)
);
CREATE TABLE IF NOT EXISTS lessons (
    id UUID PRIMARY KEY, module_id UUID NOT NULL REFERENCES course_modules(id) ON DELETE CASCADE, code VARCHAR(80) NOT NULL,
    name VARCHAR(255) NOT NULL, description TEXT, lesson_type VARCHAR(30) NOT NULL, order_index INT NOT NULL,
    passing_score NUMERIC(5,2) CHECK (passing_score BETWEEN 0 AND 100), estimated_minutes INT NOT NULL DEFAULT 0 CHECK (estimated_minutes >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(module_id, code), UNIQUE(module_id, order_index)
);
CREATE TABLE IF NOT EXISTS lesson_activities (
    id UUID PRIMARY KEY, lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE, activity_type VARCHAR(40) NOT NULL,
    title VARCHAR(255) NOT NULL, instruction TEXT, content JSONB NOT NULL DEFAULT '{}'::jsonb, order_index INT NOT NULL,
    required BOOLEAN NOT NULL DEFAULT TRUE, passing_score NUMERIC(5,2) CHECK (passing_score BETWEEN 0 AND 100),
    estimated_seconds INT NOT NULL DEFAULT 0 CHECK (estimated_seconds >= 0), active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(lesson_id, order_index)
);
CREATE TABLE IF NOT EXISTS course_enrollments (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, course_id UUID NOT NULL REFERENCES courses(id),
    status VARCHAR(30) NOT NULL DEFAULT 'ENROLLED', enrolled_at TIMESTAMPTZ NOT NULL DEFAULT now(), started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ, last_accessed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(user_id, course_id)
);
CREATE TABLE IF NOT EXISTS user_learning_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE, current_streak INT NOT NULL DEFAULT 0,
    longest_streak INT NOT NULL DEFAULT 0, total_learning_seconds BIGINT NOT NULL DEFAULT 0, total_lessons_completed INT NOT NULL DEFAULT 0,
    total_activities_completed INT NOT NULL DEFAULT 0, average_score NUMERIC(5,2) NOT NULL DEFAULT 0, last_learning_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS user_roadmap_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, roadmap_id UUID NOT NULL REFERENCES roadmaps(id),
    status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED', progress_percent NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100),
    started_at TIMESTAMPTZ, last_accessed_at TIMESTAMPTZ, completed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(user_id, roadmap_id)
);
CREATE TABLE IF NOT EXISTS user_course_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, course_id UUID NOT NULL REFERENCES courses(id), status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    progress_percent NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100), completed_modules INT NOT NULL DEFAULT 0, total_modules INT NOT NULL DEFAULT 0,
    started_at TIMESTAMPTZ, last_accessed_at TIMESTAMPTZ, completed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(user_id, course_id)
);
CREATE TABLE IF NOT EXISTS user_module_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, module_id UUID NOT NULL REFERENCES course_modules(id), status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    progress_percent NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100), completed_lessons INT NOT NULL DEFAULT 0, total_lessons INT NOT NULL DEFAULT 0,
    started_at TIMESTAMPTZ, last_accessed_at TIMESTAMPTZ, completed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(user_id, module_id)
);
CREATE TABLE IF NOT EXISTS user_lesson_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, lesson_id UUID NOT NULL REFERENCES lessons(id), current_activity_id UUID REFERENCES lesson_activities(id),
    status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED', progress_percent NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100), attempt_count INT NOT NULL DEFAULT 0,
    latest_score NUMERIC(5,2), best_score NUMERIC(5,2), learning_seconds INT NOT NULL DEFAULT 0, started_at TIMESTAMPTZ, last_accessed_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(user_id, lesson_id)
);
CREATE TABLE IF NOT EXISTS user_activity_progress (
    id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, activity_id UUID NOT NULL REFERENCES lesson_activities(id), status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    attempt_count INT NOT NULL DEFAULT 0, latest_score NUMERIC(5,2), best_score NUMERIC(5,2), user_answer JSONB, result_data JSONB, learning_seconds INT NOT NULL DEFAULT 0,
    started_at TIMESTAMPTZ, last_attempted_at TIMESTAMPTZ, completed_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(user_id, activity_id)
);
CREATE INDEX IF NOT EXISTS idx_categories_domain ON categories(domain_id, order_index);
CREATE INDEX IF NOT EXISTS idx_courses_category_status ON courses(category_id, status);
CREATE INDEX IF NOT EXISTS idx_modules_course_order ON course_modules(course_id, order_index);
CREATE INDEX IF NOT EXISTS idx_lessons_module_order ON lessons(module_id, order_index);
CREATE INDEX IF NOT EXISTS idx_activities_lesson_order ON lesson_activities(lesson_id, order_index);
CREATE INDEX IF NOT EXISTS idx_enrollments_user_status ON course_enrollments(user_id, status);
