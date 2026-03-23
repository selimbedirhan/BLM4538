-- =============================================================================
--  V3 — Rooms (Çalışma Odaları) Tablosu
--
--  Uygulama içinde oluşturulan sanal çalışma odalarının detaylarını
--  (isim, gizlilik durumu, sahip) tutar.
-- =============================================================================

CREATE TABLE rooms (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100)    NOT NULL,
    description     VARCHAR(500),
    owner_id        UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    is_private      BOOLEAN         NOT NULL DEFAULT FALSE,
    max_members     INTEGER         NOT NULL DEFAULT 10,
    invite_code     VARCHAR(20)     UNIQUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- Oda sahibine göre sorgulamak için
CREATE INDEX idx_rooms_owner_id ON rooms (owner_id);
