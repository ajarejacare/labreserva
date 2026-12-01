
package br.edu.ifsp.labreserva.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.util.ConexaoFactory;

public class AuthService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public UsuarioSessao autenticar(String email, String senha) {
        if (email == null || senha == null
                || email.trim().isEmpty() || senha.isEmpty()) {
            throw new RegraNegocioException(
                "E-mail ou senha inválidos."
            );
        }

        try (Connection conn = ConexaoFactory.obterConexao()) {
            Optional<Usuario> resultado =
                usuarioDAO.buscarPorEmail(conn, email.trim());

            if (resultado.isEmpty()
                    || !SenhaUtil.verificar(
                        senha, resultado.get().getSenhaHash()
                    )) {
                throw new RegraNegocioException(
                    "E-mail ou senha inválidos."
                );
            }

            Usuario usuario = resultado.get();

            return new UsuarioSessao(
                usuario.getId(),
                usuario.getNome(),
                usuario.getPerfil()
            );

        } catch (SQLException e) {
            throw new RegraNegocioException(
                "Não foi possível realizar o login.", e
            );
        }
    }
}
