-- =============================================================================
--  V4 — Room Members (Oda Üyeleri) Tablosu
--
--  Hangi kullanıcının hangi odada bulunduğunu tutan çoka-çok (many-to-many)
--  ilişki tablosudur. Aynı kullanıcı aynı odaya birden fazla kez eklenemez.
-- =============================================================================

CREATE TABLE room_members (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    room_id         UUID            NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    user_id         UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    joined_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    is_focusing     BOOLEAN         NOT NULL DEFAULT FALSE,

    -- Aynı kullanıcı aynı odaya birden fazla kez katılamaz
    CONSTRAINT uk_room_members_room_user UNIQUE (room_id, user_id)
);

-- Belirli bir odanın üyelerini hızlıca bulmak için
CREATE INDEX idx_room_members_room_id ON room_members (room_id);

-- Belirli bir kullanıcının üye olduğu odaları bulmak için
CREATE INDEX idx_room_members_user_id ON room_members (user_id);
