package br.edu.ifsp.labreserva.web.api;

import jakarta.servlet.http.HttpSession;

/** POST /api/auth/logout: invalida a sessão e responde 204. */
public class LogoutCommand implements Command {

    @Override
    public Resposta executar(ContextoApi contexto) {
        HttpSession sessao = contexto.requisicao().getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        return Resposta.semConteudo();
    }
}
