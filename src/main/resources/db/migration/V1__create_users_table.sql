-- =============================================================================
--  V1 — Users (Kullanıcılar) Tablosu
--
--  Uygulamadaki her bir kullanıcının kimlik bilgileri, profil ayarları
--  ve toplam istatistiklerini saklayan ana tablodur.
--
--  Diğer tüm tablolar bu tabloya Foreign Key ile bağlıdır.
-- =============================================================================

CREATE TABLE users (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    email               VARCHAR(255)    NOT NULL UNIQUE,
    username            VARCHAR(50)     NOT NULL UNIQUE,
    password_hash       VARCHAR(255)    NOT NULL,
    display_name        VARCHAR(100),
    avatar_url          VARCHAR(500),
    total_focus_minutes BIGINT          NOT NULL DEFAULT 0,
    current_streak      INTEGER         NOT NULL DEFAULT 0,
    longest_streak      INTEGER         NOT NULL DEFAULT 0,
    daily_goal_minutes  INTEGER         NOT NULL DEFAULT 120,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- Sık kullanılan sorgular için indeksler
CREATE INDEX idx_users_email    ON users (email);
CREATE INDEX idx_users_username ON users (username);
