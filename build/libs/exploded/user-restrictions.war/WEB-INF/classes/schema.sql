-- Таблица блокировок пользователей
CREATE TABLE IF NOT EXISTS user_restrictions (
    id         UUID        PRIMARY KEY,
    user_id    UUID        NOT NULL,
    block_type VARCHAR(20) NOT NULL CHECK (block_type IN ('PARTICULAR', 'TOTAL')),
    is_active  BOOLEAN     NOT NULL DEFAULT true
);

-- Индекс для быстрого поиска активных блокировок по userId
CREATE INDEX IF NOT EXISTS idx_user_restrictions_user_id
    ON user_restrictions (user_id)
    WHERE is_active = true;
