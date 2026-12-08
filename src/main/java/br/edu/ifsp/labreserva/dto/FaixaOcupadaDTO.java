package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Uma faixa de horário ocupada, como a API PÚBLICA mostra (D03).
 * Só data e horas: de propósito não existe campo para nome, e-mail, finalidade,
 * id de usuário ou status. O que não está no DTO não vaza.
 */
public class FaixaOcupadaDTO {

    private final LocalDate data;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;

    public FaixaOcupadaDTO(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
}
