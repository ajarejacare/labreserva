package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Visão agregada do dashboard (D02), montada num único objeto e usada tanto pela
 * página /admin/dashboard quanto por GET /api/dashboard.
 */
public class DashboardDTO {

    private final LocalDate inicioSemana;
    private final LocalDate fimSemana;
    private final List<OcupacaoLaboratorioDTO> ocupacaoSemanal;
    private final Map<String, Long> reservasPorStatus;
    private final List<UsoLaboratorioDTO> laboratoriosMaisUsados;
    private final HorarioProcuraDTO horarioMaiorProcura;
    private final int usuariosOnline;

    public DashboardDTO(LocalDate inicioSemana, LocalDate fimSemana,
            List<OcupacaoLaboratorioDTO> ocupacaoSemanal,
            Map<String, Long> reservasPorStatus,
            List<UsoLaboratorioDTO> laboratoriosMaisUsados,
            HorarioProcuraDTO horarioMaiorProcura, int usuariosOnline) {
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.ocupacaoSemanal = ocupacaoSemanal;
        this.reservasPorStatus = reservasPorStatus;
        this.laboratoriosMaisUsados = laboratoriosMaisUsados;
        this.horarioMaiorProcura = horarioMaiorProcura;
        this.usuariosOnline = usuariosOnline;
    }

    public LocalDate getInicioSemana() { return inicioSemana; }
    public LocalDate getFimSemana() { return fimSemana; }
    public List<OcupacaoLaboratorioDTO> getOcupacaoSemanal() { return ocupacaoSemanal; }
    public Map<String, Long> getReservasPorStatus() { return reservasPorStatus; }
    public List<UsoLaboratorioDTO> getLaboratoriosMaisUsados() { return laboratoriosMaisUsados; }
    public HorarioProcuraDTO getHorarioMaiorProcura() { return horarioMaiorProcura; }
    public int getUsuariosOnline() { return usuariosOnline; }
}
