-- Dados de exemplo do Desk Order (PostgreSQL).
--
-- Apaga todos os pedidos e itens do cardápio e carrega um cardápio de exemplo.
-- Não é executado pela aplicação; rode manualmente, com o banco do compose no ar:
--   docker compose exec db psql -U deskorder -d deskorder -f /sql/seed.sql
--
-- Cada comida e bebida é inserida primeiro em tb_item_cardapio, e o id gerado
-- é reaproveitado como chave de tb_comida ou tb_bebida (FK = PK).

-- Garante que as tabelas existam mesmo que a aplicação ainda não tenha rodado (comando do psql),
-- sem exibir os avisos de tabela já existente.
SET client_min_messages = warning;
\ir schema.sql

BEGIN;

TRUNCATE tb_pedido_item, tb_pedido, tb_comida, tb_bebida, tb_item_cardapio RESTART IDENTITY;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('X-Burguer', 2890) RETURNING id)
INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) SELECT id, 1, 350 FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Pizza Margherita', 5990) RETURNING id)
INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) SELECT id, 3, 900 FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Lasanha à bolonhesa', 4250) RETURNING id)
INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) SELECT id, 2, 700 FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Batata frita', 2200) RETURNING id)
INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) SELECT id, 2, 400 FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Salada da casa', 1980) RETURNING id)
INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) SELECT id, 1, 300 FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Refrigerante', 650) RETURNING id)
INSERT INTO tb_bebida (id, volume_ml, recipiente) SELECT id, 350, 'LATA' FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Suco de laranja', 900) RETURNING id)
INSERT INTO tb_bebida (id, volume_ml, recipiente) SELECT id, 300, 'COPO' FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Água mineral', 450) RETURNING id)
INSERT INTO tb_bebida (id, volume_ml, recipiente) SELECT id, 500, 'GARRAFA' FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Cerveja', 1400) RETURNING id)
INSERT INTO tb_bebida (id, volume_ml, recipiente) SELECT id, 600, 'GARRAFA' FROM item;

WITH item AS (INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES ('Achocolatado', 500) RETURNING id)
INSERT INTO tb_bebida (id, volume_ml, recipiente) SELECT id, 200, 'CAIXINHA' FROM item;

COMMIT;
