package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.LoginEntradaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** POST /api/auth/login: 200 com o usuário, ou 401 se e-mail/senha estiverem errados. */
public class LoginCommand implements Command {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        LoginEntradaDTO entrada = contexto.corpo(LoginEntradaDTO.class);

        UsuarioSessao usuario = authService.autenticar(entrada.getEmail(), entrada.getSenha());

        // Mesmo cuidado do login web: descarta a sessão antiga e cria uma nova (S02).
        HttpServletRequest req = contexto.requisicao();
        HttpSession antiga = req.getSession(false);
        if (antiga != null) {
            antiga.invalidate();
        }
        req.getSession(true).setAttribute("usuario", usuario);

        return Resposta.ok(Montador.paraDTO(usuario));
    }
}
