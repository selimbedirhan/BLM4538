-- =============================================================================
--  V2 — Focus Sessions (Odaklanma Oturumları) Tablosu
--
--  Kullanıcıların tamamladığı her bir odaklanma oturumunun başlangıç, bitiş,
--  mod (pomodoro/free vb.) ve durum bilgisini tutar.
-- =============================================================================

CREATE TABLE focus_sessions (
    id                UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id           UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    start_time        TIMESTAMPTZ     NOT NULL,
    end_time          TIMESTAMPTZ,
    duration_minutes  INTEGER,
    mode              VARCHAR(20)     NOT NULL,
    status            VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    room_id           UUID,

    -- mode alanı yalnızca tanımlı değerleri kabul eder
    CONSTRAINT chk_focus_sessions_mode
        CHECK (mode IN ('POMODORO', 'DEEP_WORK', 'FREE', 'CUSTOM')),

    -- status alanı yalnızca tanımlı değerleri kabul eder
    CONSTRAINT chk_focus_sessions_status
        CHECK (status IN ('ACTIVE', 'PAUSED', 'COMPLETED', 'CANCELLED'))
);

-- Kullanıcıya göre oturumları hızlı sorgulamak için
CREATE INDEX idx_focus_sessions_user_id ON focus_sessions (user_id);

-- Belirli bir durumdaki oturumları bulmak için (örn: aktif oturumlar)
CREATE INDEX idx_focus_sessions_status  ON focus_sessions (status);
