package br.edu.ifsp.labreserva.web.api;

/**
 * Um endpoint da API (padrão Command).
 *
 * O Command só traduz: lê a entrada do contexto, chama UM serviço e devolve uma
 * {@link Resposta}. Não decide regra de negócio, não converte entidade em DTO e
 * não escreve na resposta HTTP - quem escreve é o FrontController.
 */
public interface Command {

    Resposta executar(ContextoApi contexto);
}
