package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;

/** GET /api/laboratorios: 200 com a lista. */
public class ListarLaboratoriosCommand implements Command {

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        return Resposta.ok(laboratorioService.listar(contexto.usuario()));
    }
}
