ALTER TABLE subscription
    ADD CONSTRAINT IF NOT EXISTS unique_subscription
    UNIQUE NULLS NOT DISTINCT (user_id, author_id, category_id);
