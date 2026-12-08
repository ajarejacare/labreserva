package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.service.DashboardServiceImpl;

/** GET /api/dashboard (ADMIN): 200 com o DTO agregado. */
public class DashboardCommand implements Command {

    private final DashboardService dashboardService = new DashboardServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        return Resposta.ok(dashboardService.montar(contexto.usuario()));
    }
}
