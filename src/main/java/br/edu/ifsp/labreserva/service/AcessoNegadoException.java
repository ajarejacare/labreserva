package br.edu.ifsp.labreserva.service;

/** O usuário está autenticado, mas o perfil dele não permite a operação (HTTP 403). */
public class AcessoNegadoException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public AcessoNegadoException(String mensagem) {
        super(403, mensagem);
    }

    public AcessoNegadoException(String mensagem, Throwable causa) {
        super(403, mensagem, causa);
    }
}
