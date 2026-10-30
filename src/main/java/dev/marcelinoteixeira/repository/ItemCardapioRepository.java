package dev.marcelinoteixeira.repository;

import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.enums.BebidaRecipiente;
import dev.marcelinoteixeira.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositório dos itens do cardápio.
 * Cada item ocupa uma linha em {@code tb_item_cardapio} e outra em {@code tb_comida} ou {@code tb_bebida},
 * com o mesmo id. A remoção é lógica: o item é desativado e continua disponível para os pedidos que já o usam.
 */
public class ItemCardapioRepository implements Repository<ItemCardapio> {
    /** Colunas lidas por {@link #criarItem(ResultSet)}; também usadas na consulta de pedidos. */
    static final String COLUNAS_ITEM = "i.id, i.nome, i.preco_centavos, i.ativo, "
            + "c.serve_quantas_pessoas, c.peso_gramas, b.volume_ml, b.recipiente";
    /** Junções com as tabelas das subclasses; também usadas na consulta de pedidos. */
    static final String JUNCAO_SUBCLASSES = "LEFT JOIN tb_comida c ON c.id = i.id LEFT JOIN tb_bebida b ON b.id = i.id";

    private static final String SELECT = "SELECT " + COLUNAS_ITEM + " FROM tb_item_cardapio i " + JUNCAO_SUBCLASSES;

    private final Connection conexao;

    /**
     * Cria o repositório usando a conexão informada.
     *
     * @param conexao conexão aberta com o banco.
     */
    public ItemCardapioRepository(Connection conexao) {
        this.conexao = Objects.requireNonNull(conexao, "A conexão não pode ser nula");
    }

    @Override
    public int salvar(ItemCardapio item) {
        if (item.getId() != null) throw new IllegalArgumentException("O item já foi salvo");

        try {
            return Jdbc.emTransacao(conexao, () -> {
                int id = inserirItem(item);
                switch (item) {
                    case Comida comida -> inserirComida(id, comida);
                    case Bebida bebida -> inserirBebida(id, bebida);
                    default -> throw new IllegalArgumentException("Tipo de item não suportado: " + item.getClass().getSimpleName());
                }
                item.setId(id);
                return id;
            });
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível salvar o item do cardápio", e);
        }
    }

    /**
     * Busca um item pelo identificador, inclusive se já foi removido do cardápio,
     * porque os pedidos antigos continuam apontando para ele.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@link Optional#empty()} se não existir.
     */
    @Override
    public Optional<ItemCardapio> buscarPorId(Integer id) {
        try (PreparedStatement comando = conexao.prepareStatement(SELECT + " WHERE i.id = ?")) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(criarItem(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o item do cardápio", e);
        }
    }

    /**
     * Busca um item ativo do cardápio pelo nome, ignorando diferença entre maiúsculas e minúsculas.
     *
     * @param nome nome do item.
     * @return item encontrado ou {@link Optional#empty()} se não existir.
     */
    public Optional<ItemCardapio> buscarPorNome(String nome) {
        String sql = SELECT + " WHERE i.ativo AND LOWER(i.nome) = LOWER(?) ORDER BY i.id LIMIT 1";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(criarItem(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o item do cardápio", e);
        }
    }

    /**
     * Lista os itens ativos do cardápio, ordenados pelo identificador.
     *
     * @return lista com os itens do cardápio.
     */
    @Override
    public List<ItemCardapio> buscarTodos() {
        List<ItemCardapio> itens = new ArrayList<>();
        try (Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(SELECT + " WHERE i.ativo ORDER BY i.id")) {
            while (resultado.next()) {
                itens.add(criarItem(resultado));
            }
            return itens;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar o cardápio", e);
        }
    }

    /**
     * Lista apenas as comidas ativas do cardápio.
     *
     * @return lista de comidas.
     */
    public List<Comida> buscarComidas() {
        return buscarPorTipo(Comida.class);
    }

    /**
     * Lista apenas as bebidas ativas do cardápio.
     *
     * @return lista de bebidas.
     */
    public List<Bebida> buscarBebidas() {
        return buscarPorTipo(Bebida.class);
    }

    /**
     * Grava o nome, o preço e os dados específicos de comida ou bebida de um item ativo.
     *
     * @param item item com identificador.
     * @return {@code true} se o item foi atualizado; {@code false} se não existe ou foi removido.
     */
    @Override
    public boolean atualizar(ItemCardapio item) {
        Objects.requireNonNull(item.getId(), "O item ainda não foi salvo");

        try {
            return Jdbc.emTransacao(conexao, () -> {
                if (!atualizarItem(item)) return false;
                switch (item) {
                    case Comida comida -> atualizarComida(comida);
                    case Bebida bebida -> atualizarBebida(bebida);
                    default -> throw new IllegalArgumentException("Tipo de item não suportado: " + item.getClass().getSimpleName());
                }
                return true;
            });
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível atualizar o item do cardápio", e);
        }
    }

    /**
     * Remove um item do cardápio, desativando-o.
     *
     * @param id identificador do item.
     * @return {@code true} se o item foi desativado; {@code false} se não existe ou já tinha sido removido.
     */
    @Override
    public boolean remover(Integer id) {
        String sql = "UPDATE tb_item_cardapio SET ativo = FALSE WHERE id = ? AND ativo";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível remover o item do cardápio", e);
        }
    }

    /**
     * Cria uma {@link Comida} ou uma {@link Bebida} a partir da linha atual de uma consulta
     * que contém as colunas de {@link #COLUNAS_ITEM}.
     *
     * @param resultado resultado posicionado na linha do item.
     * @return item do cardápio com identificador.
     * @throws SQLException se alguma coluna não puder ser lida.
     */
    static ItemCardapio criarItem(ResultSet resultado) throws SQLException {
        String nome = resultado.getString("nome");
        int preco = resultado.getInt("preco_centavos");

        ItemCardapio item;
        if (resultado.getObject("serve_quantas_pessoas") != null) {
            item = new Comida(nome, preco, resultado.getInt("serve_quantas_pessoas"), resultado.getInt("peso_gramas"));
        } else {
            BebidaRecipiente recipiente = BebidaRecipiente.valueOf(resultado.getString("recipiente"));
            item = new Bebida(nome, preco, resultado.getInt("volume_ml"), recipiente);
        }

        item.setId(resultado.getInt("id"));
        if (!resultado.getBoolean("ativo")) item.desativar();
        return item;
    }

    /**
     * Filtra os itens ativos do cardápio por classe concreta.
     *
     * @param tipo classe usada como filtro.
     * @param <S> subtipo de item do cardápio.
     * @return lista contendo apenas itens do tipo informado.
     */
    private <S extends ItemCardapio> List<S> buscarPorTipo(Class<S> tipo) {
        return buscarTodos()
            .stream()
            .filter(tipo::isInstance)
            .map(tipo::cast)
            .toList();
    }

    /**
     * Insere os dados comuns do item em {@code tb_item_cardapio}.
     *
     * @param item item do cardápio.
     * @return identificador gerado.
     * @throws SQLException se o comando falhar.
     */
    private int inserirItem(ItemCardapio item) throws SQLException {
        String sql = "INSERT INTO tb_item_cardapio (nome, preco_centavos) VALUES (?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, item.getNome());
            comando.setInt(2, item.getPreco());
            comando.executeUpdate();
            return Jdbc.idGerado(comando);
        }
    }

    /**
     * Insere os dados específicos de uma comida em {@code tb_comida}.
     *
     * @param id identificador gerado em {@code tb_item_cardapio}.
     * @param comida comida que está sendo salva.
     * @throws SQLException se o comando falhar.
     */
    private void inserirComida(int id, Comida comida) throws SQLException {
        String sql = "INSERT INTO tb_comida (id, serve_quantas_pessoas, peso_gramas) VALUES (?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            comando.setInt(2, comida.getServeQuantasPessoas());
            comando.setInt(3, comida.getPesoEmGramas());
            comando.executeUpdate();
        }
    }

    /**
     * Insere os dados específicos de uma bebida em {@code tb_bebida}.
     *
     * @param id identificador gerado em {@code tb_item_cardapio}.
     * @param bebida bebida que está sendo salva.
     * @throws SQLException se o comando falhar.
     */
    private void inserirBebida(int id, Bebida bebida) throws SQLException {
        String sql = "INSERT INTO tb_bebida (id, volume_ml, recipiente) VALUES (?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            comando.setInt(2, bebida.getVolumeEmMl());
            comando.setString(3, bebida.getRecipiente().name());
            comando.executeUpdate();
        }
    }

    /**
     * Atualiza os dados comuns de um item ativo em {@code tb_item_cardapio}.
     *
     * @param item item do cardápio.
     * @return {@code true} se alguma linha foi alterada.
     * @throws SQLException se o comando falhar.
     */
    private boolean atualizarItem(ItemCardapio item) throws SQLException {
        String sql = "UPDATE tb_item_cardapio SET nome = ?, preco_centavos = ? WHERE id = ? AND ativo";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, item.getNome());
            comando.setInt(2, item.getPreco());
            comando.setInt(3, item.getId());
            return comando.executeUpdate() > 0;
        }
    }

    /**
     * Atualiza os dados específicos de uma comida em {@code tb_comida}.
     *
     * @param comida comida com identificador.
     * @throws SQLException se o comando falhar.
     */
    private void atualizarComida(Comida comida) throws SQLException {
        String sql = "UPDATE tb_comida SET serve_quantas_pessoas = ?, peso_gramas = ? WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, comida.getServeQuantasPessoas());
            comando.setInt(2, comida.getPesoEmGramas());
            comando.setInt(3, comida.getId());
            comando.executeUpdate();
        }
    }

    /**
     * Atualiza os dados específicos de uma bebida em {@code tb_bebida}.
     *
     * @param bebida bebida com identificador.
     * @throws SQLException se o comando falhar.
     */
    private void atualizarBebida(Bebida bebida) throws SQLException {
        String sql = "UPDATE tb_bebida SET volume_ml = ?, recipiente = ? WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, bebida.getVolumeEmMl());
            comando.setString(2, bebida.getRecipiente().name());
            comando.setInt(3, bebida.getId());
            comando.executeUpdate();
        }
    }
}
