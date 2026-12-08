package br.edu.ifsp.labreserva.service;

/** Dados de entrada ausentes ou mal formatados (HTTP 400). */
public class DadosInvalidosException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public DadosInvalidosException(String mensagem) {
        super(400, mensagem);
    }

    public DadosInvalidosException(String mensagem, Throwable causa) {
        super(400, mensagem, causa);
    }
}
