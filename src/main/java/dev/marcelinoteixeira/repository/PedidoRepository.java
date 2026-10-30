package dev.marcelinoteixeira.repository;

import dev.marcelinoteixeira.entities.Pedido;
import dev.marcelinoteixeira.enums.PedidoItemStatus;
import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositório dos pedidos.
 * O pedido fica em {@code tb_pedido} e cada {@link Pedido.Item} em {@code tb_pedido_item}, que liga o pedido
 * ao item do cardápio e guarda o preço cobrado e o status de preparo. Pedido e itens são gravados na mesma transação.
 */
public class PedidoRepository implements Repository<Pedido> {
    private static final String SELECT = "SELECT p.id AS pedido_id, p.numero_mesa, p.status AS pedido_status, p.aberto_em, "
            + "pi.id AS pedido_item_id, pi.preco_centavos AS preco_cobrado, pi.status AS item_status, "
            + ItemCardapioRepository.COLUNAS_ITEM
            + " FROM tb_pedido p"
            + " JOIN tb_pedido_item pi ON pi.pedido_id = p.id"
            + " JOIN tb_item_cardapio i ON i.id = pi.item_cardapio_id "
            + ItemCardapioRepository.JUNCAO_SUBCLASSES;

    private final Connection conexao;

    /**
     * Cria o repositório usando a conexão informada.
     *
     * @param conexao conexão aberta com o banco.
     */
    public PedidoRepository(Connection conexao) {
        this.conexao = Objects.requireNonNull(conexao, "A conexão não pode ser nula");
    }

    /**
     * Insere o pedido e todos os seus itens numa única transação.
     *
     * @param pedido pedido que ainda não foi salvo.
     * @return identificador gerado para o pedido.
     */
    @Override
    public int salvar(Pedido pedido) {
        if (pedido.getId() != null) throw new IllegalArgumentException("O pedido já foi salvo");

        try {
            return Jdbc.emTransacao(conexao, () -> {
                int id = inserirPedido(pedido);
                pedido.setId(id);
                for (Pedido.Item item : pedido.getItens()) {
                    inserirItem(id, item);
                }
                return id;
            });
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível salvar o pedido", e);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(Integer id) {
        try (PreparedStatement comando = conexao.prepareStatement(SELECT + " WHERE p.id = ? ORDER BY pi.id")) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return criarPedidos(resultado).stream().findFirst();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o pedido", e);
        }
    }

    @Override
    public List<Pedido> buscarTodos() {
        try (Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(SELECT + " ORDER BY p.id, pi.id")) {
            return criarPedidos(resultado);
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os pedidos", e);
        }
    }

    /**
     * Grava a mesa e o status do pedido, o status de cada item e os itens novos, numa única transação.
     *
     * @param pedido pedido com identificador.
     * @return {@code true} se o pedido foi atualizado; {@code false} se não existe no banco.
     */
    @Override
    public boolean atualizar(Pedido pedido) {
        Integer id = Objects.requireNonNull(pedido.getId(), "O pedido ainda não foi salvo");

        try {
            return Jdbc.emTransacao(conexao, () -> {
                if (!atualizarPedido(pedido)) return false;
                for (Pedido.Item item : pedido.getItens()) {
                    if (item.getId() == null) {
                        inserirItem(id, item);
                    } else {
                        atualizarItem(item);
                    }
                }
                return true;
            });
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível atualizar o pedido", e);
        }
    }

    /**
     * Remove o pedido. Os itens do pedido são apagados pelo banco ({@code ON DELETE CASCADE}).
     *
     * @param id identificador do pedido.
     * @return {@code true} se o pedido foi removido; {@code false} se não existe.
     */
    @Override
    public boolean remover(Integer id) {
        try (PreparedStatement comando = conexao.prepareStatement("DELETE FROM tb_pedido WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível remover o pedido", e);
        }
    }

    /**
     * Monta os pedidos a partir do resultado da consulta, que traz uma linha por item do pedido.
     * As linhas de um mesmo pedido são agrupadas no mesmo {@link Pedido.Builder}.
     *
     * @param resultado resultado da consulta, ordenado por pedido.
     * @return pedidos com seus itens, na ordem da consulta.
     * @throws SQLException se alguma coluna não puder ser lida.
     */
    private List<Pedido> criarPedidos(ResultSet resultado) throws SQLException {
        Map<Integer, Pedido.Builder> builders = new LinkedHashMap<>();

        while (resultado.next()) {
            int pedidoId = resultado.getInt("pedido_id");
            Pedido.Builder builder = builders.get(pedidoId);
            if (builder == null) {
                builder = new Pedido.Builder()
                    .comId(pedidoId)
                    .paraMesa(resultado.getInt("numero_mesa"))
                    .comStatus(PedidoStatus.valueOf(resultado.getString("pedido_status")))
                    .abertoEm(resultado.getObject("aberto_em", LocalDateTime.class));
                builders.put(pedidoId, builder);
            }

            builder.adicionarItem(
                resultado.getInt("pedido_item_id"),
                ItemCardapioRepository.criarItem(resultado),
                resultado.getInt("preco_cobrado"),
                PedidoItemStatus.valueOf(resultado.getString("item_status"))
            );
        }

        return builders.values()
            .stream()
            .map(Pedido.Builder::build)
            .toList();
    }

    /**
     * Insere os dados do pedido em {@code tb_pedido}.
     *
     * @param pedido pedido que está sendo salvo.
     * @return identificador gerado.
     * @throws SQLException se o comando falhar.
     */
    private int inserirPedido(Pedido pedido) throws SQLException {
        String sql = "INSERT INTO tb_pedido (numero_mesa, status, aberto_em) VALUES (?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, pedido.getNumeroMesa());
            comando.setString(2, pedido.getStatus().name());
            comando.setObject(3, pedido.getAbertoEm());
            comando.executeUpdate();
            return Jdbc.idGerado(comando);
        }
    }

    /**
     * Insere um item do pedido em {@code tb_pedido_item} e define nele o identificador gerado.
     *
     * @param pedidoId identificador do pedido.
     * @param item item do pedido.
     * @throws SQLException se o comando falhar.
     */
    private void inserirItem(int pedidoId, Pedido.Item item) throws SQLException {
        String sql = "INSERT INTO tb_pedido_item (pedido_id, item_cardapio_id, preco_centavos, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, pedidoId);
            comando.setInt(2, item.getItemCardapio().getId());
            comando.setInt(3, item.getPrecoEmCentavos());
            comando.setString(4, item.getStatus().name());
            comando.executeUpdate();
            item.setId(Jdbc.idGerado(comando));
        }
    }

    /**
     * Atualiza a mesa e o status do pedido em {@code tb_pedido}.
     *
     * @param pedido pedido com identificador.
     * @return {@code true} se alguma linha foi alterada.
     * @throws SQLException se o comando falhar.
     */
    private boolean atualizarPedido(Pedido pedido) throws SQLException {
        String sql = "UPDATE tb_pedido SET numero_mesa = ?, status = ? WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, pedido.getNumeroMesa());
            comando.setString(2, pedido.getStatus().name());
            comando.setInt(3, pedido.getId());
            return comando.executeUpdate() > 0;
        }
    }

    /**
     * Atualiza o status de preparo de um item em {@code tb_pedido_item}.
     *
     * @param item item do pedido com identificador.
     * @throws SQLException se o comando falhar.
     */
    private void atualizarItem(Pedido.Item item) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement("UPDATE tb_pedido_item SET status = ? WHERE id = ?")) {
            comando.setString(1, item.getStatus().name());
            comando.setInt(2, item.getId());
            comando.executeUpdate();
        }
    }
}
