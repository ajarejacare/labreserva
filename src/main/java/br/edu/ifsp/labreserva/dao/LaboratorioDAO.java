
package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifsp.labreserva.model.Laboratorio;

public class LaboratorioDAO {

    private static final String COLUNAS =
            "id, codigo, nome, capacidade, recursos, ativo";

    // Insere um laboratório e recupera o ID gerado pelo MySQL.
    public Laboratorio inserir(Connection conn, Laboratorio laboratorio) {
        String sql = "INSERT INTO laboratorios "
                + "(codigo, nome, capacidade, recursos, ativo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, laboratorio.getCodigo());
            ps.setString(2, laboratorio.getNome());
            ps.setInt(3, laboratorio.getCapacidade());
            ps.setString(4, laboratorio.getRecursos());
            ps.setBoolean(5, laboratorio.isAtivo());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    laboratorio.setId(rs.getLong(1));
                } else {
                    throw new SQLException("ID do laboratório não foi gerado.");
                }
            }

            return laboratorio;

        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir laboratório", e);
        }
    }

    // Atualiza os dados de um laboratório existente.
    public boolean atualizar(Connection conn, Laboratorio laboratorio) {
        String sql = "UPDATE laboratorios SET codigo = ?, nome = ?, "
                + "capacidade = ?, recursos = ?, ativo = ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, laboratorio.getCodigo());
            ps.setString(2, laboratorio.getNome());
            ps.setInt(3, laboratorio.getCapacidade());
            ps.setString(4, laboratorio.getRecursos());
            ps.setBoolean(5, laboratorio.isAtivo());
            ps.setLong(6, laboratorio.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar laboratório", e);
        }
    }

    // Busca um laboratório pelo ID.
    public Optional<Laboratorio> buscarPorId(Connection conn, long id) {
        String sql = "SELECT " + COLUNAS
                + " FROM laboratorios WHERE id = ?";

        return buscarUm(conn, sql, id);
    }

    // Busca um laboratório pelo código.
    public Optional<Laboratorio> buscarPorCodigo(
            Connection conn, String codigo) {

        String sql = "SELECT " + COLUNAS
                + " FROM laboratorios WHERE codigo = ?";

        return buscarUm(conn, sql, codigo);
    }

    // Lista todos os laboratórios.
    public List<Laboratorio> listarTodos(Connection conn) {
        String sql = "SELECT " + COLUNAS
                + " FROM laboratorios ORDER BY codigo";

        return consultar(conn, sql);
    }

    // Lista somente os laboratórios ativos.
    public List<Laboratorio> listarAtivos(Connection conn) {
        String sql = "SELECT " + COLUNAS
                + " FROM laboratorios WHERE ativo = TRUE ORDER BY codigo";

        return consultar(conn, sql);
    }

    // Busca e bloqueia o registro durante uma transação.
    public Optional<Laboratorio> buscarPorIdParaAtualizar(
            Connection conn, long id) {

        String sql = "SELECT " + COLUNAS
                + " FROM laboratorios WHERE id = ? FOR UPDATE";

        return buscarUm(conn, sql, id);
    }

    private Optional<Laboratorio> buscarUm(
            Connection conn, String sql, Object parametro) {

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, parametro);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapear(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar laboratório", e);
        }
    }

    private List<Laboratorio> consultar(
            Connection conn, String sql) {

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Laboratorio> laboratorios = new ArrayList<>();

            while (rs.next()) {
                laboratorios.add(mapear(rs));
            }

            return laboratorios;

        } catch (SQLException e) {
            throw new DaoException("Erro ao consultar laboratórios", e);
        }
    }

    private Laboratorio mapear(ResultSet rs) throws SQLException {

        Laboratorio laboratorio = new Laboratorio();

        laboratorio.setId(rs.getLong("id"));
        laboratorio.setCodigo(rs.getString("codigo"));
        laboratorio.setNome(rs.getString("nome"));
        laboratorio.setCapacidade(rs.getInt("capacidade"));
        laboratorio.setRecursos(rs.getString("recursos"));
        laboratorio.setAtivo(rs.getBoolean("ativo"));

        return laboratorio;
    }
}
