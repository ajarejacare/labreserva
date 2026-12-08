package br.edu.ifsp.labreserva.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntSupplier;

import br.edu.ifsp.labreserva.dao.DashboardDAO;
import br.edu.ifsp.labreserva.dao.DashboardDAO.LinhaOcupacao;
import br.edu.ifsp.labreserva.dao.DashboardDAO.LinhaProcura;
import br.edu.ifsp.labreserva.dao.DashboardDAO.LinhaUso;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.HorarioProcuraDTO;
import br.edu.ifsp.labreserva.dto.OcupacaoLaboratorioDTO;
import br.edu.ifsp.labreserva.dto.UsoLaboratorioDTO;
import br.edu.ifsp.labreserva.listener.ContadorSessoes;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.util.Transacao;

public class DashboardServiceImpl implements DashboardService {

    /** Segunda a sexta, das 07h às 23h: 5 dias x 16 horas = 80 horas por laboratório. */
    private static final int HORAS_DISPONIVEIS_NA_SEMANA = 5 * 16;
    private static final int TAMANHO_RANKING = 3;

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final IntSupplier usuariosOnline;

    /** Uso normal: a contagem de online vem do HttpSessionListener (ContadorSessoes). */
    public DashboardServiceImpl() {
        this(ContadorSessoes::totalOnline);
    }

    /** Permite informar outra fonte para a contagem (útil em testes). */
    public DashboardServiceImpl(IntSupplier usuariosOnline) {
        this.usuariosOnline = usuariosOnline;
    }

    @Override
    public DashboardDTO montar(UsuarioSessao administrador) {
        if (administrador == null || !administrador.isAdmin()) {
            throw new AcessoNegadoException("Apenas administradores podem ver o dashboard.");
        }

        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = segunda.plusDays(6);

        return Transacao.consultar(conn -> {

            // Cada número abaixo é resposta de UMA consulta agregada (GROUP BY) no banco.
            List<OcupacaoLaboratorioDTO> ocupacao = new ArrayList<>();
            for (LinhaOcupacao l : dashboardDAO.ocupacaoSemanal(conn, segunda, domingo,
                    HORAS_DISPONIVEIS_NA_SEMANA)) {
                ocupacao.add(new OcupacaoLaboratorioDTO(l.codigo, l.nome, l.percentual));
            }

            Map<String, Long> totaisDoBanco = dashboardDAO.contarPorStatus(conn);
            Map<String, Long> porStatus = new LinkedHashMap<>();
            for (StatusReserva status : StatusReserva.values()) {
                // Status sem nenhuma reserva não aparece no GROUP BY: mostramos 0.
                porStatus.put(status.name(), totaisDoBanco.getOrDefault(status.name(), 0L));
            }

            List<UsoLaboratorioDTO> maisUsados = new ArrayList<>();
            for (LinhaUso l : dashboardDAO.maisUsados(conn, TAMANHO_RANKING)) {
                maisUsados.add(new UsoLaboratorioDTO(l.codigo, l.nome, l.total));
            }

            Optional<LinhaProcura> procura = dashboardDAO.horarioMaiorProcura(conn);
            HorarioProcuraDTO horario = procura
                    .map(p -> new HorarioProcuraDTO(String.format("%02d:00", p.hora), p.total))
                    .orElse(null);

            return new DashboardDTO(segunda, domingo, ocupacao, porStatus, maisUsados,
                    horario, usuariosOnline.getAsInt());
        });
    }
}
