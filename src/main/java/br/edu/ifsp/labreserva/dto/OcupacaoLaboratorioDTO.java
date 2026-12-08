package br.edu.ifsp.labreserva.dto;

/** Ocupação da semana de um laboratório, em porcentagem (0 a 100). */
public class OcupacaoLaboratorioDTO {

    private final String codigo;
    private final String nome;
    private final double percentual;

    public OcupacaoLaboratorioDTO(String codigo, String nome, double percentual) {
        this.codigo = codigo;
        this.nome = nome;
        this.percentual = percentual;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public double getPercentual() { return percentual; }
}
