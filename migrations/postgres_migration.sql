-- Adds nome_completo to eleitores, drops posicao from eleitores, and adds posicao to candidatos

ALTER TABLE eleitores
  ADD COLUMN IF NOT EXISTS nome_completo VARCHAR(255);

ALTER TABLE eleitores
  DROP COLUMN IF EXISTS posicao;

ALTER TABLE candidatos
  ADD COLUMN IF NOT EXISTS posicao VARCHAR(50);

-- UPDATE candidatos SET posicao = 'CHEFE' WHERE posicao IS NULL;
