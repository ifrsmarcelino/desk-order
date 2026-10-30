-- Schema do Desk Order (PostgreSQL).
--
-- Mapeamento objeto-relacional:
--   * Herança ItemCardapio -> Comida/Bebida: uma tabela por classe. tb_comida e tb_bebida
--     usam como chave primária a mesma chave de tb_item_cardapio (FK = PK).
--   * Enums gravados como VARCHAR com o name() da constante, restritos por CHECK.
--   * Remoção de itens do cardápio é lógica (coluna ativo), para preservar o histórico
--     dos pedidos; por isso tb_pedido_item bloqueia a exclusão física (ON DELETE RESTRICT).
--   * Pedido.Item (composição): os itens são apagados junto com o pedido (ON DELETE CASCADE)
--     e guardam uma cópia do preço do momento em que entraram no pedido.
--   * O limite de itens por pedido (PedidoService.MAX_ITENS) é validado na aplicação.

CREATE TABLE IF NOT EXISTS tb_item_cardapio (
    id             INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome           VARCHAR(100) NOT NULL,
    preco_centavos INTEGER      NOT NULL CHECK (preco_centavos > 0),
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS tb_comida (
    id                    INTEGER PRIMARY KEY REFERENCES tb_item_cardapio (id) ON DELETE CASCADE,
    serve_quantas_pessoas INTEGER NOT NULL CHECK (serve_quantas_pessoas > 0),
    peso_gramas           INTEGER NOT NULL CHECK (peso_gramas > 0)
);

CREATE TABLE IF NOT EXISTS tb_bebida (
    id         INTEGER     PRIMARY KEY REFERENCES tb_item_cardapio (id) ON DELETE CASCADE,
    volume_ml  INTEGER     NOT NULL CHECK (volume_ml > 0),
    recipiente VARCHAR(20) NOT NULL CHECK (recipiente IN ('COPO', 'LATA', 'GARRAFA', 'CAIXINHA'))
);

CREATE TABLE IF NOT EXISTS tb_pedido (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero_mesa INTEGER     NOT NULL CHECK (numero_mesa > 0),
    status      VARCHAR(20) NOT NULL DEFAULT 'AGUARDANDO'
                CHECK (status IN ('AGUARDANDO', 'PROCESSANDO', 'ENCERRADO', 'CANCELADO')),
    aberto_em   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tb_pedido_item (
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pedido_id        INTEGER     NOT NULL REFERENCES tb_pedido (id) ON DELETE CASCADE,
    item_cardapio_id INTEGER     NOT NULL REFERENCES tb_item_cardapio (id) ON DELETE RESTRICT,
    preco_centavos   INTEGER     NOT NULL CHECK (preco_centavos > 0),
    status           VARCHAR(20) NOT NULL DEFAULT 'AGUARDANDO'
                     CHECK (status IN ('AGUARDANDO', 'EM_PREPARO', 'FINALIZADO', 'ENTREGUE', 'CANCELADO'))
);
