-- =============================================================================
--  V8 — Focus Sessions Tablosuna Timer Alanları Eklendi
--
--  4. Hafta: Duraklatma/devam mekanizması için gerekli ek alanlar.
--  - paused_at:           Oturumun en son duraklatıldığı an
--  - accumulated_seconds: Duraklatmalardan önceki toplam geçen süre (saniye)
-- =============================================================================

ALTER TABLE focus_sessions
    ADD COLUMN paused_at           TIMESTAMPTZ,
    ADD COLUMN accumulated_seconds BIGINT NOT NULL DEFAULT 0;

-- Constraint'i ACTIVE → RUNNING olarak güncelle (SessionStatus enum ile uyum)
ALTER TABLE focus_sessions
    DROP CONSTRAINT IF EXISTS chk_focus_sessions_status;

ALTER TABLE focus_sessions
    ADD CONSTRAINT chk_focus_sessions_status
        CHECK (status IN ('RUNNING', 'PAUSED', 'COMPLETED', 'CANCELLED'));

-- Mevcut 'ACTIVE' kayıtları 'RUNNING' olarak güncelle
UPDATE focus_sessions SET status = 'RUNNING' WHERE status = 'ACTIVE';
