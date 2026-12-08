package br.edu.ifsp.labreserva.service;

/**
 * Base de todas as falhas "esperadas" da aplicação.
 *
 * Cada subclasse carrega o status HTTP que a API deve devolver, assim a camada web
 * (Page Controllers e Commands) só precisa traduzir a exceção, sem decidir regra nenhuma.
 *
 *   ConflitoHorarioException      -> 409
 *   RegraNegocioException         -> 422
 *   NaoEncontradoException        -> 404
 *   AcessoNegadoException         -> 403
 *   DadosInvalidosException       -> 400
 *   CredenciaisInvalidasException -> 401
 */
public abstract class AplicacaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int statusHttp;

    protected AplicacaoException(int statusHttp, String mensagem) {
        super(mensagem);
        this.statusHttp = statusHttp;
    }

    protected AplicacaoException(int statusHttp, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.statusHttp = statusHttp;
    }

    public int getStatusHttp() {
        return statusHttp;
    }
}
