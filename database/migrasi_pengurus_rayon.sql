-- Jalankan SATU KALI untuk database SISJEM yang sudah pernah dibuat sebelumnya.
-- Jangan jalankan jika database baru dibuat dari db_sisjem.sql versi terbaru.
USE db_sisjem;

ALTER TABLE rayon
  ADD COLUMN id_koordinator INT NULL,
  ADD COLUMN id_sekretaris INT NULL,
  ADD COLUMN id_bendahara INT NULL;

ALTER TABLE rayon
  ADD CONSTRAINT fk_rayon_koordinator FOREIGN KEY (id_koordinator)
    REFERENCES jemaat(id_jemaat) ON DELETE SET NULL,
  ADD CONSTRAINT fk_rayon_sekretaris FOREIGN KEY (id_sekretaris)
    REFERENCES jemaat(id_jemaat) ON DELETE SET NULL,
  ADD CONSTRAINT fk_rayon_bendahara FOREIGN KEY (id_bendahara)
    REFERENCES jemaat(id_jemaat) ON DELETE SET NULL;
