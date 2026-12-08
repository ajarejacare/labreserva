package br.edu.ifsp.labreserva.dto;

/** Hora do dia em que mais reservas começam (ex.: "10:00" com 5 reservas). */
public class HorarioProcuraDTO {

    private final String hora;
    private final long totalReservas;

    public HorarioProcuraDTO(String hora, long totalReservas) {
        this.hora = hora;
        this.totalReservas = totalReservas;
    }

    public String getHora() { return hora; }
    public long getTotalReservas() { return totalReservas; }
}
