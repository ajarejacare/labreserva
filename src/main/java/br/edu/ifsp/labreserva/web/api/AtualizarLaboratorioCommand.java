package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;

/** PUT /api/laboratorios/{id} (ADMIN): 200, 400 (dados inválidos) ou 404 (id não existe). */
public class AtualizarLaboratorioCommand implements Command {

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        LaboratorioEntradaDTO entrada = contexto.corpo(LaboratorioEntradaDTO.class);

        return Resposta.ok(laboratorioService.atualizar(
                contexto.usuario(), contexto.idDoCaminho(), Montador.paraEntidade(entrada)));
    }
}
