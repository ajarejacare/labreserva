package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.Montador;

/** GET /api/auth/me: devolve quem está logado (o filtro já respondeu 401 se ninguém estiver). */
public class MeCommand implements Command {

    @Override
    public Resposta executar(ContextoApi contexto) {
        return Resposta.ok(Montador.paraDTO(contexto.usuario()));
    }
}
