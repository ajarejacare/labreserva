package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Reserva como a API e as páginas mostram.
 *
 * Além dos dados da reserva traz o código do laboratório e o nome de quem reservou
 * (para as telas não precisarem buscar isso) e "podeCancelar", já calculado pelo
 * serviço com a regra de 1 hora de antecedência. Assim a JSP só exibe o botão.
 *
 * Em consultas de agenda, usuarioNome e finalidade vêm nulos para quem não é
 * dono da reserva nem administrador.
 */
public class ReservaDTO {

    private final Long id;
    private final Long laboratorioId;
    private final String laboratorioCodigo;
    private final Long usuarioId;
    private final String usuarioNome;
    private final LocalDate data;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;
    private final int participantes;
    private final String finalidade;
    private final String status;
    private final LocalDateTime criadaEm;
    private final String grupoRecorrencia;
    private final boolean podeCancelar;

    public ReservaDTO(Long id, Long laboratorioId, String laboratorioCodigo,
            Long usuarioId, String usuarioNome, LocalDate data, LocalTime horaInicio,
            LocalTime horaFim, int participantes, String finalidade, String status,
            LocalDateTime criadaEm, String grupoRecorrencia, boolean podeCancelar) {
        this.id = id;
        this.laboratorioId = laboratorioId;
        this.laboratorioCodigo = laboratorioCodigo;
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.participantes = participantes;
        this.finalidade = finalidade;
        this.status = status;
        this.criadaEm = criadaEm;
        this.grupoRecorrencia = grupoRecorrencia;
        this.podeCancelar = podeCancelar;
    }

    public Long getId() { return id; }
    public Long getLaboratorioId() { return laboratorioId; }
    public String getLaboratorioCodigo() { return laboratorioCodigo; }
    public Long getUsuarioId() { return usuarioId; }
    public String getUsuarioNome() { return usuarioNome; }
    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public int getParticipantes() { return participantes; }
    public String getFinalidade() { return finalidade; }
    public String getStatus() { return status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public String getGrupoRecorrencia() { return grupoRecorrencia; }
    public boolean isPodeCancelar() { return podeCancelar; }
}
