-- Ajuste de conteúdo para PRODUÇÃO: categorias representam os jogos/atividades em si.
-- Executar primeiro em DES/HML e validar no endpoint GET /api/categorias.

BEGIN;

-- Garante que categorias úteis para a UI existam e estejam ativas.
UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Padel');
INSERT INTO categorias (nome, ativo)
SELECT 'Padel', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Padel'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Beach Tennis');
INSERT INTO categorias (nome, ativo)
SELECT 'Beach Tennis', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Beach Tennis'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Tênis');
INSERT INTO categorias (nome, ativo)
SELECT 'Tênis', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Tênis'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Futebol');
INSERT INTO categorias (nome, ativo)
SELECT 'Futebol', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Futebol'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Vôlei');
INSERT INTO categorias (nome, ativo)
SELECT 'Vôlei', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Vôlei'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Basquete');
INSERT INTO categorias (nome, ativo)
SELECT 'Basquete', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Basquete'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Corrida');
INSERT INTO categorias (nome, ativo)
SELECT 'Corrida', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Corrida'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Natação');
INSERT INTO categorias (nome, ativo)
SELECT 'Natação', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Natação'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Catan');
INSERT INTO categorias (nome, ativo)
SELECT 'Catan', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Catan'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Xadrez');
INSERT INTO categorias (nome, ativo)
SELECT 'Xadrez', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Xadrez'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Truco');
INSERT INTO categorias (nome, ativo)
SELECT 'Truco', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Truco'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Poker');
INSERT INTO categorias (nome, ativo)
SELECT 'Poker', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Poker'));

UPDATE categorias SET ativo = TRUE WHERE lower(nome) = lower('Board Games');
INSERT INTO categorias (nome, ativo)
SELECT 'Board Games', TRUE
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE lower(nome) = lower('Board Games'));

-- Desativa categorias conceituais/legadas, caso tenham sido cadastradas como se fossem tipos.
-- Não exclui registros para evitar quebrar vínculos já existentes.
UPDATE categorias
   SET ativo = FALSE
 WHERE upper(nome) IN (
    'ESPORTE_INDIVIDUAL',
    'ESPORTE_DUPLA',
    'ESPORTE_COLETIVO',
    'BOARDGAME',
    'E_GAMES',
    'CARD_GAMES'
 );

COMMIT;
