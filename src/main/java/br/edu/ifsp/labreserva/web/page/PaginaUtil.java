package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Pequenas ajudas compartilhadas pelos Page Controllers.
 *
 * Mensagem de confirmação "uma única vez" (W03): depois de um POST com sucesso o
 * controller chama {@link #avisar}, faz redirect, e a página seguinte chama
 * {@link #exibirAviso}, que passa a mensagem para a requisição E APAGA da sessão.
 * Se o usuário apertar F5, a mensagem não volta.
 */
final class PaginaUtil {

    private static final String CHAVE_AVISO = "aviso";

    private PaginaUtil() {
    }

    /** Usuário logado (o filtro de autenticação já garantiu que existe). */
    static UsuarioSessao usuario(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        return sessao == null ? null : (UsuarioSessao) sessao.getAttribute("usuario");
    }

    /** Guarda a mensagem para a próxima página. */
    static void avisar(HttpServletRequest request, String mensagem) {
        request.getSession().setAttribute(CHAVE_AVISO, mensagem);
    }

    /** Move a mensagem da sessão para a requisição (atributo "aviso") e a remove da sessão. */
    static void exibirAviso(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);

        if (sessao != null && sessao.getAttribute(CHAVE_AVISO) != null) {
            request.setAttribute(CHAVE_AVISO, sessao.getAttribute(CHAVE_AVISO));
            sessao.removeAttribute(CHAVE_AVISO);
        }
    }

    static String caminho(HttpServletRequest request, String destino) {
        return request.getContextPath() + destino;
    }
}
