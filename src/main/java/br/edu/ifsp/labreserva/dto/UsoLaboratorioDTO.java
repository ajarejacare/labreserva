package br.edu.ifsp.labreserva.dto;

/** Laboratório e quantas reservas confirmadas ele tem (ranking dos mais usados). */
public class UsoLaboratorioDTO {

    private final String codigo;
    private final String nome;
    private final long reservasConfirmadas;

    public UsoLaboratorioDTO(String codigo, String nome, long reservasConfirmadas) {
        this.codigo = codigo;
        this.nome = nome;
        this.reservasConfirmadas = reservasConfirmadas;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public long getReservasConfirmadas() { return reservasConfirmadas; }
}
