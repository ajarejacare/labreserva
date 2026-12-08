package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** DELETE /api/reservas/{id}: 204, 403 (não é o dono), 404 ou 422 (fora do prazo / já encerrada). */
public class CancelarReservaCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        reservaService.cancelar(contexto.usuario(), contexto.idDoCaminho());
        return Resposta.semConteudo();
    }
}
