package br.edu.ifsp.labreserva.dto;

/** Formato de toda resposta de erro da API: {"erro": "mensagem"}. */
public class ErroDTO {

    private final String erro;

    public ErroDTO(String erro) {
        this.erro = erro;
    }

    public String getErro() { return erro; }
}
