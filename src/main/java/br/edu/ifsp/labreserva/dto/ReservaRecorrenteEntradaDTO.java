package br.edu.ifsp.labreserva.dto;

/**
 * Corpo de POST /api/reservas/recorrentes: os mesmos campos da reserva comum
 * mais a quantidade de semanas (de 2 a 8). A data é a da primeira ocorrência.
 */
public class ReservaRecorrenteEntradaDTO extends ReservaEntradaDTO {

    private Integer semanas;

    public Integer getSemanas() { return semanas; }
}
