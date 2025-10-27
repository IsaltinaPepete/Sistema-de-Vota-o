-- SQLite migration script
-- SQLite doesn't support DROP COLUMN; to remove a column we recreate the table.
-- This script will:
-- 1) Add nome_completo column to eleitores (if not present)
-- 2) Recreate eleitores without posicao column (if posicao exists)
-- 3) Add posicao column to candidatos (if not present)

PRAGMA foreign_keys=off;
BEGIN TRANSACTION;

-- 1) Add nome_completo to eleitores if not exists
ALTER TABLE eleitores ADD COLUMN nome_completo TEXT;

-- 2) If 'posicao' column exists in eleitores, recreate table without it
-- Note: adjust column definitions/types to match your current schema

-- Create temporary table with desired columns
CREATE TABLE IF NOT EXISTS eleitores_new (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  identificador TEXT,
  nome_completo TEXT
  -- add other columns that exist in your original schema except 'posicao'
);

-- Copy data from old table to new table (ignores posicao)
INSERT INTO eleitores_new (id, identificador, nome_completo)
SELECT id, identificador, nome_completo FROM eleitores;

-- Drop old table and rename
DROP TABLE eleitores;
ALTER TABLE eleitores_new RENAME TO eleitores;

-- 3) Add posicao to candidatos if not exists
ALTER TABLE candidatos ADD COLUMN posicao TEXT;

COMMIT;
PRAGMA foreign_keys=on;
