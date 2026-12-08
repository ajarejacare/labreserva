package br.edu.ifsp.labreserva.service;

/** O recurso pedido não existe (laboratório, reserva...) (HTTP 404). */
public class NaoEncontradoException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public NaoEncontradoException(String mensagem) {
        super(404, mensagem);
    }

    public NaoEncontradoException(String mensagem, Throwable causa) {
        super(404, mensagem, causa);
    }
}
