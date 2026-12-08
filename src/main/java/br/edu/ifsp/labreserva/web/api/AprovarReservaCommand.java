package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** PATCH /api/reservas/{id}/aprovar (ADMIN): 204, 403, 404 ou 409 (conflito de horário). */
public class AprovarReservaCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        reservaService.aprovar(contexto.usuario(), contexto.idDoCaminho());
        return Resposta.semConteudo();
    }
}
