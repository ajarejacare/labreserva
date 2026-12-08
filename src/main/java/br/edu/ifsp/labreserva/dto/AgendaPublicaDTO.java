package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.util.List;

/** Resposta de GET /api/publico/agenda: faixas ocupadas da semana, sem dados de pessoas. */
public class AgendaPublicaDTO {

    private final String laboratorio;
    private final String nomeLaboratorio;
    private final LocalDate inicioSemana;
    private final LocalDate fimSemana;
    private final List<FaixaOcupadaDTO> faixasOcupadas;

    public AgendaPublicaDTO(String laboratorio, String nomeLaboratorio,
            LocalDate inicioSemana, LocalDate fimSemana,
            List<FaixaOcupadaDTO> faixasOcupadas) {
        this.laboratorio = laboratorio;
        this.nomeLaboratorio = nomeLaboratorio;
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.faixasOcupadas = faixasOcupadas;
    }

    public String getLaboratorio() { return laboratorio; }
    public String getNomeLaboratorio() { return nomeLaboratorio; }
    public LocalDate getInicioSemana() { return inicioSemana; }
    public LocalDate getFimSemana() { return fimSemana; }
    public List<FaixaOcupadaDTO> getFaixasOcupadas() { return faixasOcupadas; }
}
