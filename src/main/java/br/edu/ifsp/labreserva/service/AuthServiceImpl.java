package br.edu.ifsp.labreserva.service;

import java.util.Optional;

import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.util.Transacao;

public class AuthServiceImpl implements AuthService {

    /** Mesma frase para e-mail inexistente e senha errada (S01). */
    private static final String MENSAGEM_LOGIN_INVALIDO = "E-mail ou senha inválidos.";

    /**
     * Hash "de mentira" (32 bytes zerados). Quando o e-mail não existe, conferimos a
     * senha contra ele só para gastar o mesmo tempo de um login de verdade. Sem isso,
     * quem mede o tempo de resposta descobriria quais e-mails estão cadastrados.
     */
    private static final String HASH_FALSO =
            "210000:AAAAAAAAAAAAAAAAAAAAAA==:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    public UsuarioSessao autenticar(String email, String senha) {
        if (email == null || senha == null || email.trim().isEmpty() || senha.isEmpty()) {
            throw new CredenciaisInvalidasException(MENSAGEM_LOGIN_INVALIDO);
        }

        Optional<Usuario> encontrado = Transacao.consultar(
                conn -> usuarioDAO.buscarPorEmail(conn, email.trim()));

        if (encontrado.isEmpty()) {
            SenhaUtil.verificar(senha, HASH_FALSO);
            throw new CredenciaisInvalidasException(MENSAGEM_LOGIN_INVALIDO);
        }

        Usuario usuario = encontrado.get();

        if (!SenhaUtil.verificar(senha, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException(MENSAGEM_LOGIN_INVALIDO);
        }

        return new UsuarioSessao(usuario.getId(), usuario.getNome(), usuario.getPerfil());
    }

    @Override
    public UsuarioSessao obterPorEmail(UsuarioSessao administrador, String email) {
        if (administrador == null || !administrador.isAdmin()) {
            throw new AcessoNegadoException("Apenas administradores podem consultar usuários.");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o e-mail do usuário.");
        }

        Usuario usuario = Transacao.consultar(
                        conn -> usuarioDAO.buscarPorEmail(conn, email.trim()))
                .orElseThrow(() -> new NaoEncontradoException(
                        "Usuário não encontrado: " + email.trim()));

        return new UsuarioSessao(usuario.getId(), usuario.getNome(), usuario.getPerfil());
    }
}
