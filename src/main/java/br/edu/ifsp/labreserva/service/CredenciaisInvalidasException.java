package br.edu.ifsp.labreserva.service;

/** E-mail ou senha incorretos (HTTP 401). */
public class CredenciaisInvalidasException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public CredenciaisInvalidasException(String mensagem) {
        super(401, mensagem);
    }

    public CredenciaisInvalidasException(String mensagem, Throwable causa) {
        super(401, mensagem, causa);
    }
}
