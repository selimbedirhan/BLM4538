-- =============================================================================
--  V6 — Daily Stats (Günlük İstatistikler) Tablosu
--
--  Hızlı erişim için kullanıcıların günlük bazda toplam çalıştıkları
--  dakikaları saklar. Heatmap grafiği için optimize edilmiştir.
-- =============================================================================

CREATE TABLE daily_stats (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    date            DATE            NOT NULL,
    total_minutes   INTEGER         NOT NULL DEFAULT 0,
    session_count   INTEGER         NOT NULL DEFAULT 0,

    -- Her kullanıcı için her gün yalnızca bir kayıt olabilir
    CONSTRAINT uk_daily_stats_user_date UNIQUE (user_id, date)
);

-- Heatmap için: belirli bir kullanıcının tüm günlük verilerini çekmek
CREATE INDEX idx_daily_stats_user_id_date ON daily_stats (user_id, date);
