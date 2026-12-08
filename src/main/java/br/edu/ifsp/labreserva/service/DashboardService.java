package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.model.UsuarioSessao;

/** Contrato do dashboard do administrador (D02). */
public interface DashboardService {

    /**
     * Monta, num único DTO, a visão agregada do uso: ocupação da semana por
     * laboratório, reservas por status, 3 laboratórios mais usados, horário de
     * maior procura e usuários on-line.
     *
     * @throws AcessoNegadoException se quem pede não é ADMIN
     */
    DashboardDTO montar(UsuarioSessao administrador);
}
