package br.edu.ifsp.labreserva.service;

/** Uma regra de negócio foi violada (antecedência, duração, limite de reservas, prazo de cancelamento...) (HTTP 422). */
public class RegraNegocioException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(422, mensagem);
    }

    public RegraNegocioException(String mensagem, Throwable causa) {
        super(422, mensagem, causa);
    }
}
