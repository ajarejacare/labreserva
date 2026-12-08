package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** POST /api/reservas: 201, 400 (dados), 409 (conflito) ou 422 (regra violada). */
public class CriarReservaCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        ReservaEntradaDTO entrada = contexto.corpo(ReservaEntradaDTO.class);

        return Resposta.criado(
                reservaService.reservar(contexto.usuario(), Montador.paraEntidade(entrada)));
    }
}
