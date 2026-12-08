package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;

public class UsuarioDAO {

    private static final String COLUNAS = "id, nome, email, senha_hash, perfil";

    /** J04: devolve o usuário com o id gerado pelo banco. */
    public Usuario inserir(Connection conn, Usuario u) {
        String sql = "INSERT INTO usuarios (nome, email, senha_hash, perfil) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getLong(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir usuário", e);
        }
    }

    public Optional<Usuario> buscarPorId(Connection conn, long id) {
        return buscarUm(conn, "SELECT " + COLUNAS + " FROM usuarios WHERE id = ?", id);
    }

    public Optional<Usuario> buscarPorEmail(Connection conn, String email) {
        return buscarUm(conn, "SELECT " + COLUNAS + " FROM usuarios WHERE email = ?", email);
    }

    /**
     * Trava a linha do usuário até o fim da transação. Serve para que duas reservas
     * simultâneas do mesmo aluno (em laboratórios diferentes) não furem o limite de 2.
     */
    public Optional<Usuario> buscarPorIdParaAtualizar(Connection conn, long id) {
        return buscarUm(conn, "SELECT " + COLUNAS + " FROM usuarios WHERE id = ? FOR UPDATE", id);
    }

    private Optional<Usuario> buscarUm(Connection conn, String sql, Object parametro) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar usuário", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        return u;
    }
}