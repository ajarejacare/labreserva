package br.edu.ifsp.labreserva.service;

import java.util.List;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.UsuarioSessao;

/** Contrato dos laboratórios: consulta para todos, cadastro e edição só para ADMIN. */
public interface LaboratorioService {

    /** ADMIN vê todos (inclusive inativos); os outros perfis veem só os ativos. */
    List<LaboratorioDTO> listar(UsuarioSessao usuario);

    /** Somente laboratórios ativos (os únicos que aceitam reservas). */
    List<LaboratorioDTO> listarAtivos(UsuarioSessao usuario);

    /** @throws NaoEncontradoException se o id não existe */
    LaboratorioDTO buscarPorId(UsuarioSessao usuario, long id);

    /** @throws NaoEncontradoException se o código não existe */
    LaboratorioDTO buscarPorCodigo(UsuarioSessao usuario, String codigo);

    /**
     * @throws AcessoNegadoException se quem pede não é ADMIN
     * @throws DadosInvalidosException se os dados não passam no validador ou o código já existe
     */
    LaboratorioDTO cadastrar(UsuarioSessao administrador, Laboratorio laboratorio);

    /**
     * Substitui os dados do laboratório.
     *
     * @throws AcessoNegadoException se quem pede não é ADMIN
     * @throws NaoEncontradoException se o id não existe
     * @throws DadosInvalidosException se os dados não passam no validador ou o código já é de outro
     */
    LaboratorioDTO atualizar(UsuarioSessao administrador, long id, Laboratorio dados);

    /** Ativa ou desativa um laboratório (laboratório inativo não recebe reservas). */
    LaboratorioDTO alterarAtivo(UsuarioSessao administrador, long id, boolean ativo);
}
