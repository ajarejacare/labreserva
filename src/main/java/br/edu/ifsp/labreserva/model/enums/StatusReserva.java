package br.edu.ifsp.labreserva.model.enums;

/**
 * Situações possíveis de uma reserva.
 * Somente PENDENTE e CONFIRMADA ocupam a faixa de horário (são "ativas").
 */
public enum StatusReserva {
    PENDENTE,
    CONFIRMADA,
    RECUSADA,
    CANCELADA;

    /** Indica se a reserva ainda ocupa o horário do laboratório. */
    public boolean isAtiva() {
        return this == PENDENTE || this == CONFIRMADA;
    }
}
