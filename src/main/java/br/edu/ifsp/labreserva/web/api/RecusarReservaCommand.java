package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** PATCH /api/reservas/{id}/recusar (ADMIN): 204, 403 ou 404. */
public class RecusarReservaCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        reservaService.recusar(contexto.usuario(), contexto.idDoCaminho());
        return Resposta.semConteudo();
    }
}
