package br.edu.ifsp.labreserva.service;

import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

import br.edu.ifsp.labreserva.dao.DaoException;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.util.Transacao;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

public class LaboratorioServiceImpl implements LaboratorioService {

    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    public List<LaboratorioDTO> listar(UsuarioSessao usuario) {
        exigirAutenticado(usuario);

        List<Laboratorio> laboratorios = Transacao.consultar(
                conn -> usuario.isAdmin()
                        ? laboratorioDAO.listarTodos(conn)
                        : laboratorioDAO.listarAtivos(conn));

        return Montador.paraDTOsLaboratorio(laboratorios);
    }

    @Override
    public List<LaboratorioDTO> listarAtivos(UsuarioSessao usuario) {
        exigirAutenticado(usuario);

        return Montador.paraDTOsLaboratorio(
                Transacao.consultar(laboratorioDAO::listarAtivos));
    }

    @Override
    public LaboratorioDTO buscarPorId(UsuarioSessao usuario, long id) {
        exigirAutenticado(usuario);

        Laboratorio lab = Transacao.consultar(conn -> laboratorioDAO.buscarPorId(conn, id))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
        return Montador.paraDTO(lab);
    }

    @Override
    public LaboratorioDTO buscarPorCodigo(UsuarioSessao usuario, String codigo) {
        exigirAutenticado(usuario);

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o código do laboratório.");
        }

        Laboratorio lab = Transacao.consultar(conn -> laboratorioDAO.buscarPorCodigo(conn, codigo.trim()))
                .orElseThrow(() -> new NaoEncontradoException(
                        "Laboratório não encontrado: " + codigo.trim()));
        return Montador.paraDTO(lab);
    }

    @Override
    public LaboratorioDTO cadastrar(UsuarioSessao administrador, Laboratorio laboratorio) {
        exigirAdmin(administrador, "cadastrar laboratórios");
        validar(laboratorio);
        normalizar(laboratorio);

        try {
            Laboratorio salvo = Transacao.executar(conn -> {
                exigirCodigoLivre(conn, laboratorio.getCodigo(), null);
                return laboratorioDAO.inserir(conn, laboratorio);
            });
            return Montador.paraDTO(salvo);
        } catch (DaoException e) {
            throw traduzirCodigoDuplicado(e, laboratorio.getCodigo());
        }
    }

    @Override
    public LaboratorioDTO atualizar(UsuarioSessao administrador, long id, Laboratorio dados) {
        exigirAdmin(administrador, "editar laboratórios");
        validar(dados);
        normalizar(dados);

        try {
            Laboratorio salvo = Transacao.executar(conn -> {
                Laboratorio existente = laboratorioDAO.buscarPorIdParaAtualizar(conn, id)
                        .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

                exigirCodigoLivre(conn, dados.getCodigo(), existente.getId());

                existente.setCodigo(dados.getCodigo());
                existente.setNome(dados.getNome());
                existente.setCapacidade(dados.getCapacidade());
                existente.setRecursos(dados.getRecursos());
                existente.setAtivo(dados.isAtivo());

                laboratorioDAO.atualizar(conn, existente);
                return existente;
            });
            return Montador.paraDTO(salvo);
        } catch (DaoException e) {
            throw traduzirCodigoDuplicado(e, dados.getCodigo());
        }
    }

    @Override
    public LaboratorioDTO alterarAtivo(UsuarioSessao administrador, long id, boolean ativo) {
        exigirAdmin(administrador, "ativar ou desativar laboratórios");

        Laboratorio salvo = Transacao.executar(conn -> {
            Laboratorio existente = laboratorioDAO.buscarPorIdParaAtualizar(conn, id)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

            existente.setAtivo(ativo);
            laboratorioDAO.atualizar(conn, existente);
            return existente;
        });
        return Montador.paraDTO(salvo);
    }

    // ---------- apoio ----------

    private void validar(Laboratorio laboratorio) {
        List<String> erros = validator.validar(laboratorio);
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(String.join(" ", erros));
        }
    }

    private void normalizar(Laboratorio laboratorio) {
        laboratorio.setCodigo(laboratorio.getCodigo().trim());
        laboratorio.setNome(laboratorio.getNome().trim());
        if (laboratorio.getRecursos() != null) {
            laboratorio.setRecursos(laboratorio.getRecursos().trim());
        }
    }

    /** Garante que nenhum OUTRO laboratório usa o código (idPermitido = o próprio, ao editar). */
    private void exigirCodigoLivre(Connection conn, String codigo, Long idPermitido) {
        Optional<Laboratorio> outro = laboratorioDAO.buscarPorCodigo(conn, codigo);

        if (outro.isPresent() && !outro.get().getId().equals(idPermitido)) {
            throw new DadosInvalidosException("Já existe um laboratório com o código " + codigo + ".");
        }
    }

    /** Se mesmo assim o banco recusou por UNIQUE (corrida entre dois cadastros), explica bem. */
    private RuntimeException traduzirCodigoDuplicado(DaoException e, String codigo) {
        Throwable causa = e;
        while (causa != null) {
            if (causa instanceof SQLIntegrityConstraintViolationException) {
                return new DadosInvalidosException(
                        "Já existe um laboratório com o código " + codigo + ".");
            }
            causa = causa.getCause();
        }
        return e;
    }

    private void exigirAutenticado(UsuarioSessao usuario) {
        if (usuario == null || usuario.getId() == null || usuario.getPerfil() == null) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
    }

    private void exigirAdmin(UsuarioSessao usuario, String acao) {
        exigirAutenticado(usuario);
        if (!usuario.isAdmin()) {
            throw new AcessoNegadoException("Apenas administradores podem " + acao + ".");
        }
    }
}
