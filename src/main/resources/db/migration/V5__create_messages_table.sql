-- =============================================================================
--  V5 — Messages (Mesajlar) Tablosu
--
--  Odalar içinde atılan sohbet mesajlarını, gönderen kişi ve tarih
--  bilgisiyle birlikte tutar. "Sessiz Sohbet" mekanizmasının parçasıdır.
-- =============================================================================

CREATE TABLE messages (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    room_id         UUID            NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    sender_id       UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content         VARCHAR(1000)   NOT NULL,
    sent_at         TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- Belirli bir odanın mesajlarını kronolojik sırada getirmek için
CREATE INDEX idx_messages_room_id_sent_at ON messages (room_id, sent_at);
