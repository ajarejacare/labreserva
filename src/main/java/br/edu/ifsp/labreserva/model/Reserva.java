package br.edu.ifsp.labreserva.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.edu.ifsp.labreserva.model.enums.StatusReserva;

/** Entidade da tabela "reservas". */
public class Reserva {

    private Long id;
    private Long laboratorioId;
    private Long usuarioId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int participantes;
    private String finalidade;
    private StatusReserva status;
    private LocalDateTime criadaEm;
    /** Identifica as ocorrências de uma mesma recorrência; nulo nas reservas avulsas. */
    private String grupoRecorrencia;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLaboratorioId() { return laboratorioId; }
    public void setLaboratorioId(Long laboratorioId) { this.laboratorioId = laboratorioId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }

    public int getParticipantes() { return participantes; }
    public void setParticipantes(int participantes) { this.participantes = participantes; }

    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }

    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }

    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }

    public String getGrupoRecorrencia() { return grupoRecorrencia; }
    public void setGrupoRecorrencia(String grupoRecorrencia) { this.grupoRecorrencia = grupoRecorrencia; }
}
