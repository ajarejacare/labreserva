package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.ReservaRecorrenteEntradaDTO;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** POST /api/reservas/recorrentes (PROFESSOR/ADMIN): 201 com todas as ocorrências, ou nenhuma (tudo ou nada). */
public class CriarReservaRecorrenteCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        ReservaRecorrenteEntradaDTO entrada = contexto.corpo(ReservaRecorrenteEntradaDTO.class);

        if (entrada.getSemanas() == null) {
            throw new DadosInvalidosException("Informe a quantidade de semanas (de 2 a 8).");
        }

        return Resposta.criado(reservaService.reservarRecorrente(
                contexto.usuario(), Montador.paraEntidade(entrada), entrada.getSemanas()));
    }
}
