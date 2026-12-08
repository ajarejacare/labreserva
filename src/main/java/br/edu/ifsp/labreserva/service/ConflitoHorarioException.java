package br.edu.ifsp.labreserva.service;

/** Já existe uma reserva ativa que se sobrepõe à faixa pedida (HTTP 409). */
public class ConflitoHorarioException extends AplicacaoException {

    private static final long serialVersionUID = 1L;

    public ConflitoHorarioException(String mensagem) {
        super(409, mensagem);
    }

    public ConflitoHorarioException(String mensagem, Throwable causa) {
        super(409, mensagem, causa);
    }
}
