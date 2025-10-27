-- MySQL migration script
-- Adds nome_completo to eleitores, removes position from eleitores (if exists), and adds posicao to candidatos

-- Add nome_completo to eleitores if it does not exist
ALTER TABLE eleitores
  ADD COLUMN IF NOT EXISTS nome_completo VARCHAR(255);

-- Drop position from eleitores if exists (MySQL 8.0+ supports IF EXISTS)
ALTER TABLE eleitores
  DROP COLUMN IF EXISTS position;

-- Add posicao to candidatos if it does not exist
ALTER TABLE candidatos
  ADD COLUMN IF NOT EXISTS posicao VARCHAR(50);

-- Optional: initialize existing candidates' position to NULL (no-op) or a default
-- UPDATE candidatos SET position = 'CHEFE' WHERE position IS NULL; -- uncomment if you want a default
