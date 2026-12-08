package br.edu.ifsp.labreserva.service;

import java.time.LocalDate;
import java.util.List;

import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

/**
 * Todas as operações sobre reservas (L01). É a mesma fronteira para a web, para a
 * API REST e para o importador de linha de comando: cada um só traduz a sua entrada
 * e a sua saída, e as regras de negócio vivem aqui (L02).
 *
 * Erros chegam como exceções da aplicação:
 *   DadosInvalidosException       400  campo ausente ou mal formatado
 *   AcessoNegadoException         403  perfil não permite
 *   NaoEncontradoException        404  laboratório ou reserva inexistente
 *   ConflitoHorarioException      409  faixa já ocupada
 *   RegraNegocioException         422  regra violada (antecedência, duração, limites, prazo...)
 */
public interface ReservaService {

    /**
     * Cria uma reserva avulsa. A checagem de conflito e a inserção acontecem na mesma
     * transação, com o laboratório travado (J05): duas requisições simultâneas para
     * a mesma faixa nunca geram duas reservas.
     *
     * Aluno gera PENDENTE; professor e admin geram CONFIRMADA.
     */
    ReservaDTO reservar(UsuarioSessao usuario, Reserva reserva);

    /**
     * Cria a mesma reserva toda semana, de 2 a 8 semanas (só PROFESSOR e ADMIN).
     * É tudo ou nada (J06): se alguma semana falhar nenhuma é gravada e a mensagem
     * de erro lista as datas que falharam. A data da reserva é a da 1ª ocorrência.
     */
    List<ReservaDTO> reservarRecorrente(UsuarioSessao usuario, Reserva reserva, int semanas);

    /** Cancela: o dono até 1 hora antes do início; o admin a qualquer momento. */
    void cancelar(UsuarioSessao usuario, long reservaId);

    /**
     * Aprova uma pendente (só ADMIN). Confere os conflitos de novo e muda o status
     * na mesma transação (J07).
     */
    void aprovar(UsuarioSessao administrador, long reservaId);

    /** Recusa uma pendente (só ADMIN). */
    void recusar(UsuarioSessao administrador, long reservaId);

    /**
     * Reservas ativas (pendentes e confirmadas) de um laboratório entre duas datas.
     * Nome de quem reservou e finalidade só aparecem para o dono e para o admin.
     */
    List<ReservaDTO> agenda(UsuarioSessao usuario, long laboratorioId, LocalDate inicio, LocalDate fim);

    /** Todas as reservas do usuário, em qualquer status. */
    List<ReservaDTO> minhasReservas(UsuarioSessao usuario);

    /** Reservas aguardando aprovação (só ADMIN). */
    List<ReservaDTO> pendentes(UsuarioSessao administrador);

    /**
     * Listagem da API: o usuário comum recebe as suas; o ADMIN recebe todas.
     * Os filtros de status e laboratório são opcionais (null = sem filtro).
     */
    List<ReservaDTO> listarReservas(UsuarioSessao usuario, StatusReserva status, Long laboratorioId);

    /**
     * Agenda pública da semana que contém a data (sem login): só as faixas
     * ocupadas, sem nenhum dado de quem reservou (D03).
     *
     * @param data qualquer dia da semana desejada; null = semana atual
     * @throws NaoEncontradoException se o código do laboratório não existe
     */
    AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate data);
}
