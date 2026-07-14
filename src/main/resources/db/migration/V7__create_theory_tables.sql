CREATE TABLE IF NOT EXISTS theory_topics (
    id UUID PRIMARY KEY,
    title TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    level VARCHAR(10) NOT NULL,
    order_index INT NOT NULL
);

CREATE TABLE IF NOT EXISTS theory_contents (
    id UUID PRIMARY KEY,
    topic_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    extra_data JSONB,
    CONSTRAINT fk_theory_contents_topic
        FOREIGN KEY (topic_id)
        REFERENCES theory_topics (id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_theory_topics_order_index
    ON theory_topics (order_index);

CREATE INDEX IF NOT EXISTS idx_theory_contents_topic_id
    ON theory_contents (topic_id);
