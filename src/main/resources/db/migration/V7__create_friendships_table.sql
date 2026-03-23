-- =============================================================================
--  V7 — Friendships (Arkadaşlıklar / Takip) Tablosu
--
--  Kullanıcıların birbirlerini takip etme durumlarını yönetir.
--  Tek yönlü (unidirectional) ilişki: A→B takip varken B→A otomatik değildir.
-- =============================================================================

CREATE TABLE friendships (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    follower_id     UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    following_id    UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    -- Aynı kullanıcı aynı kişiyi birden fazla kez takip edemez
    CONSTRAINT uk_friendships_follower_following UNIQUE (follower_id, following_id),

    -- Kullanıcı kendisini takip edemez
    CONSTRAINT chk_friendships_no_self_follow CHECK (follower_id != following_id)
);

-- Belirli bir kullanıcının takip ettiklerini bulmak için
CREATE INDEX idx_friendships_follower_id  ON friendships (follower_id);

-- Belirli bir kullanıcıyı takip edenleri bulmak için
CREATE INDEX idx_friendships_following_id ON friendships (following_id);
