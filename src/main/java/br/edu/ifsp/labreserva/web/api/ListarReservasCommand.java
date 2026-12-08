package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** GET /api/reservas?status=&laboratorio=: usuário vê as suas, ADMIN vê todas (com filtros). */
public class ListarReservasCommand implements Command {

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        StatusReserva status = lerStatus(contexto.parametro("status"));
        Long laboratorio = lerNumero(contexto.parametro("laboratorio"));

        return Resposta.ok(reservaService.listarReservas(contexto.usuario(), status, laboratorio));
    }

    private StatusReserva lerStatus(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return StatusReserva.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException(
                    "Status inválido. Use PENDENTE, CONFIRMADA, RECUSADA ou CANCELADA.");
        }
    }

    private Long lerNumero(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("O parâmetro 'laboratorio' deve ser o id numérico.");
        }
    }
}
