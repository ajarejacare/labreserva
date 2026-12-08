package br.edu.ifsp.labreserva.model.enums;

/**
 * Perfis de acesso do sistema.
 * ALUNO     -> consulta agendas e solicita reservas (precisam de aprovação).
 * PROFESSOR -> reservas já nascem confirmadas e pode fazer reserva recorrente.
 * ADMIN     -> pode tudo: aprovar, recusar, cadastrar laboratórios e ver o dashboard.
 */
public enum Perfil {
    ALUNO,
    PROFESSOR,
    ADMIN
}
