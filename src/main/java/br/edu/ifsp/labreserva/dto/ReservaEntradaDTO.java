package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Corpo de POST /api/reservas.
 * Datas no formato AAAA-MM-DD e horas no formato HH:mm.
 */
public class ReservaEntradaDTO {

    private Long laboratorioId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private Integer participantes;
    private String finalidade;

    public Long getLaboratorioId() { return laboratorioId; }
    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public Integer getParticipantes() { return participantes; }
    public String getFinalidade() { return finalidade; }
}
