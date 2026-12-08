package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** GET /api/publico/agenda?lab=&data= (sem login): 200 com as faixas ocupadas, ou 404. */
public class AgendaPublicaCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        return Resposta.ok(reservaService.agendaPublica(
                contexto.parametro("lab"), contexto.parametroData("data")));
    }
}
