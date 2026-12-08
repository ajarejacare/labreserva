package br.edu.ifsp.labreserva.web.api;

/** Status HTTP e corpo (DTO) que o Command quer devolver. Corpo nulo = sem conteúdo. */
public class Resposta {

    private final int status;
    private final Object corpo;

    private Resposta(int status, Object corpo) {
        this.status = status;
        this.corpo = corpo;
    }

    public static Resposta ok(Object corpo) { return new Resposta(200, corpo); }
    public static Resposta criado(Object corpo) { return new Resposta(201, corpo); }
    public static Resposta semConteudo() { return new Resposta(204, null); }

    /** Resposta de erro no formato padrão {"erro": "mensagem"}. */
    public static Resposta erro(int status, String mensagem) {
        return new Resposta(status, new br.edu.ifsp.labreserva.dto.ErroDTO(mensagem));
    }

    public int getStatus() { return status; }
    public Object getCorpo() { return corpo; }
}
