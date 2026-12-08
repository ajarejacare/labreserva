package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;

/** POST /api/laboratorios (ADMIN): 201 com o laboratório criado, 400 se os dados forem inválidos. */
public class CriarLaboratorioCommand implements Command {

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    public Resposta executar(ContextoApi contexto) {
        LaboratorioEntradaDTO entrada = contexto.corpo(LaboratorioEntradaDTO.class);

        return Resposta.criado(
                laboratorioService.cadastrar(contexto.usuario(), Montador.paraEntidade(entrada)));
    }
}
