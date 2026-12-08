package br.edu.ifsp.labreserva.dto;

/**
 * Corpo de POST /api/laboratorios e PUT /api/laboratorios/{id}.
 * Os campos são "Integer"/"Boolean" (e não int/boolean) para dar para saber
 * quando o cliente esqueceu de enviar o campo.
 */
public class LaboratorioEntradaDTO {

    private String codigo;
    private String nome;
    private Integer capacidade;
    private String recursos;
    private Boolean ativo;

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public Integer getCapacidade() { return capacidade; }
    public String getRecursos() { return recursos; }
    public Boolean getAtivo() { return ativo; }
}
