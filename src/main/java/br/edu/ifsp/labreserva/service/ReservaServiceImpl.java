package br.edu.ifsp.labreserva.service;

import java.sql.Connection;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.dto.FaixaOcupadaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.util.Transacao;
import br.edu.ifsp.labreserva.validator.ReservaValidator;

/**
 * Implementação das regras da seção 2 do enunciado.
 *
 * Esta classe não usa nenhuma classe da API de Servlets (L03): ela não sabe se quem chamou
 * foi uma página, a API ou o importador. Quem está agindo chega sempre como parâmetro.
 *
 * Toda operação que grava usa {@link Transacao#executar}, que cuida de commit,
 * rollback e de devolver a conexão ao pool (N03).
 */
public class ReservaServiceImpl implements ReservaService {

    private static final LocalTime HORA_ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime HORA_FECHAMENTO = LocalTime.of(23, 0);
    private static final int MAX_ANTECEDENCIA_DIAS = 30;
    private static final int LIMITE_FUTURAS_ALUNO = 2;
    private static final int HORAS_MAX_ALUNO = 2;
    private static final int HORAS_MAX_PROFESSOR_ADMIN = 4;
    private static final int SEMANAS_MIN = 2;
    private static final int SEMANAS_MAX = 8;

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ReservaValidator validator = new ReservaValidator();

    // =====================================================================
    // Criar reserva avulsa (J05)
    // =====================================================================

    @Override
    public ReservaDTO reservar(UsuarioSessao usuario, Reserva reserva) {
        exigirAutenticado(usuario);
        exigirFormatoValido(reserva);

        return Transacao.executar(conn -> {

            // Aluno: trava a própria linha para o limite de 2 reservas não ser furado
            // por dois pedidos simultâneos em laboratórios diferentes.
            if (usuario.getPerfil() == Perfil.ALUNO) {
                usuarioDAO.buscarPorIdParaAtualizar(conn, usuario.getId());
            }

            // Trava o laboratório até o commit: quem chegar depois, espera.
            Laboratorio laboratorio = bloquearLaboratorio(conn, reserva.getLaboratorioId());

            validarRegras(usuario, reserva, laboratorio, true);

            exigirSemConflito(conn, laboratorio, reserva, 0L);

            if (usuario.getPerfil() == Perfil.ALUNO) {
                int futuras = reservaDAO.contarFuturasAtivas(
                        conn, usuario.getId(), LocalDate.now(), LocalTime.now());

                if (futuras >= LIMITE_FUTURAS_ALUNO) {
                    throw new RegraNegocioException(
                            "O aluno já possui o limite máximo de "
                                    + LIMITE_FUTURAS_ALUNO + " reservas futuras ativas.");
                }
                reserva.setStatus(StatusReserva.PENDENTE);
            } else {
                reserva.setStatus(StatusReserva.CONFIRMADA);
            }

            reserva.setUsuarioId(usuario.getId());
            reserva.setGrupoRecorrencia(null);
            reserva.setFinalidade(reserva.getFinalidade().trim());

            Reserva criada = reservaDAO.inserir(conn, reserva);
            return converter(usuario, criada, laboratorio.getCodigo(), usuario.getNome());
        });
    }

    // =====================================================================
    // Criar reserva recorrente (J06)
    // =====================================================================

    @Override
    public List<ReservaDTO> reservarRecorrente(UsuarioSessao usuario, Reserva modelo, int semanas) {
        exigirAutenticado(usuario);

        if (usuario.getPerfil() == Perfil.ALUNO) {
            throw new AcessoNegadoException(
                    "Somente professores e administradores podem criar reservas recorrentes.");
        }

        if (semanas < SEMANAS_MIN || semanas > SEMANAS_MAX) {
            throw new DadosInvalidosException(
                    "A recorrência deve ter entre " + SEMANAS_MIN + " e " + SEMANAS_MAX + " semanas.");
        }

        exigirFormatoValido(modelo);

        return Transacao.executar(conn -> {
            Laboratorio laboratorio = bloquearLaboratorio(conn, modelo.getLaboratorioId());

            // Passo 1: confere TODAS as semanas antes de gravar qualquer uma.
            List<LocalDate> datas = new ArrayList<>();
            List<String> falhas = new ArrayList<>();
            boolean houveViolacaoDeRegra = false;

            for (int i = 0; i < semanas; i++) {
                LocalDate data = modelo.getData().plusWeeks(i);
                datas.add(data);

                Reserva ocorrencia = copiar(modelo);
                ocorrencia.setData(data);

                try {
                    // Os 30 dias de antecedência valem só para a 1ª ocorrência.
                    validarRegras(usuario, ocorrencia, laboratorio, i == 0);
                } catch (RegraNegocioException e) {
                    houveViolacaoDeRegra = true;
                    falhas.add(data + ": " + e.getMessage());
                    continue;
                }

                if (!reservaDAO.listarAtivasSobrepostas(conn, laboratorio.getId(), data,
                        ocorrencia.getHoraInicio(), ocorrencia.getHoraFim(), 0L).isEmpty()) {
                    falhas.add(data + ": horário já ocupado por outra reserva ativa.");
                }
            }

            // Se qualquer semana falhou, nada foi gravado até aqui: é só avisar.
            if (!falhas.isEmpty()) {
                String mensagem = "A recorrência não foi criada. Datas com falha: "
                        + String.join(" | ", falhas);

                throw houveViolacaoDeRegra
                        ? new RegraNegocioException(mensagem)
                        : new ConflitoHorarioException(mensagem);
            }

            // Passo 2: todas passaram, então grava todas (se uma falhar, rollback total).
            String grupo = UUID.randomUUID().toString();
            List<ReservaDTO> criadas = new ArrayList<>();

            for (LocalDate data : datas) {
                Reserva nova = copiar(modelo);
                nova.setData(data);
                nova.setUsuarioId(usuario.getId());
                nova.setStatus(StatusReserva.CONFIRMADA);
                nova.setGrupoRecorrencia(grupo);
                nova.setFinalidade(modelo.getFinalidade().trim());

                Reserva gravada = reservaDAO.inserir(conn, nova);
                criadas.add(converter(usuario, gravada, laboratorio.getCodigo(), usuario.getNome()));
            }

            return criadas;
        });
    }

    // =====================================================================
    // Aprovar, recusar e cancelar (J07)
    // =====================================================================

    @Override
    public void aprovar(UsuarioSessao administrador, long reservaId) {
        exigirAdmin(administrador, "aprovar reservas");

        Transacao.executarSemRetorno(conn -> {
            Reserva reserva = buscarParaAtualizar(conn, reservaId);
            Laboratorio laboratorio = bloquearLaboratorio(conn, reserva.getLaboratorioId());

            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Somente reservas pendentes podem ser aprovadas.");
            }

            // Confere os conflitos de novo: a situação pode ter mudado desde o pedido.
            // Passa o id da própria reserva para ela não conflitar consigo mesma.
            if (!reservaDAO.listarAtivasSobrepostas(conn, laboratorio.getId(), reserva.getData(),
                    reserva.getHoraInicio(), reserva.getHoraFim(), reserva.getId()).isEmpty()) {
                throw new ConflitoHorarioException(
                        "Não é possível aprovar: o horário entrou em conflito com outra reserva ativa.");
            }

            reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.CONFIRMADA);
        });
    }

    @Override
    public void recusar(UsuarioSessao administrador, long reservaId) {
        exigirAdmin(administrador, "recusar reservas");

        Transacao.executarSemRetorno(conn -> {
            Reserva reserva = buscarParaAtualizar(conn, reservaId);

            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Somente reservas pendentes podem ser recusadas.");
            }

            reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.RECUSADA);
        });
    }

    @Override
    public void cancelar(UsuarioSessao usuario, long reservaId) {
        exigirAutenticado(usuario);

        Transacao.executarSemRetorno(conn -> {
            Reserva reserva = buscarParaAtualizar(conn, reservaId);

            boolean dono = usuario.getId().equals(reserva.getUsuarioId());

            if (!usuario.isAdmin() && !dono) {
                throw new AcessoNegadoException("Você não pode cancelar a reserva de outra pessoa.");
            }

            if (!reserva.getStatus().isAtiva()) {
                throw new RegraNegocioException("Esta reserva não pode mais ser cancelada.");
            }

            if (!usuario.isAdmin() && passouDoPrazoDeCancelamento(reserva)) {
                throw new RegraNegocioException(
                        "O cancelamento deve ser feito com pelo menos 1 hora de antecedência. "
                                + "Depois disso, só o administrador pode cancelar.");
            }

            reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.CANCELADA);
        });
    }

    // =====================================================================
    // Consultas
    // =====================================================================

    @Override
    public List<ReservaDTO> agenda(UsuarioSessao usuario, long laboratorioId,
            LocalDate inicio, LocalDate fim) {
        exigirAutenticado(usuario);

        return Transacao.consultar(conn -> {
            laboratorioDAO.buscarPorId(conn, laboratorioId)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

            return converterLista(conn, usuario,
                    reservaDAO.listarAgenda(conn, laboratorioId, inicio, fim));
        });
    }

    @Override
    public List<ReservaDTO> minhasReservas(UsuarioSessao usuario) {
        exigirAutenticado(usuario);

        return Transacao.consultar(conn -> converterLista(conn, usuario,
                reservaDAO.listarPorUsuario(conn, usuario.getId())));
    }

    @Override
    public List<ReservaDTO> pendentes(UsuarioSessao administrador) {
        exigirAdmin(administrador, "ver as reservas pendentes");

        return Transacao.consultar(conn -> converterLista(conn, administrador,
                reservaDAO.listarPendentes(conn)));
    }

    @Override
    public List<ReservaDTO> listarReservas(UsuarioSessao usuario, StatusReserva status,
            Long laboratorioId) {
        exigirAutenticado(usuario);

        Long filtroUsuario = usuario.isAdmin() ? null : usuario.getId();

        return Transacao.consultar(conn -> converterLista(conn, usuario,
                reservaDAO.listarPorFiltros(conn, filtroUsuario, status, laboratorioId)));
    }

    @Override
    public AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate data) {
        if (codigoLaboratorio == null || codigoLaboratorio.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o código do laboratório no parâmetro 'lab'.");
        }

        LocalDate base = data != null ? data : LocalDate.now();
        LocalDate segunda = base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = segunda.plusDays(6);

        return Transacao.consultar(conn -> {
            Laboratorio laboratorio = laboratorioDAO.buscarPorCodigo(conn, codigoLaboratorio.trim())
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

            // Só data e horas saem daqui (Montador.paraFaixa): nada de quem reservou.
            List<FaixaOcupadaDTO> faixas = new ArrayList<>();
            for (Reserva r : reservaDAO.listarAgenda(conn, laboratorio.getId(), segunda, domingo)) {
                faixas.add(Montador.paraFaixa(r));
            }

            return new AgendaPublicaDTO(
                    laboratorio.getCodigo(), laboratorio.getNome(), segunda, domingo, faixas);
        });
    }

    // =====================================================================
    // Regras reutilizadas
    // =====================================================================

    /** 400: campos ausentes ou mal formados (usa o mesmo validador das telas). */
    private void exigirFormatoValido(Reserva reserva) {
        List<String> erros = validator.validarFormato(reserva);

        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(String.join(" ", erros));
        }
    }

    /**
     * 422: regras de negócio que dependem do calendário e do laboratório.
     * Lança na primeira regra violada.
     *
     * @param checarAntecedenciaMaxima false nas semanas 2+ de uma recorrência
     */
    private void validarRegras(UsuarioSessao usuario, Reserva reserva, Laboratorio laboratorio,
            boolean checarAntecedenciaMaxima) {

        if (!laboratorio.isAtivo()) {
            throw new RegraNegocioException("O laboratório está inativo e não recebe reservas.");
        }

        LocalDate hoje = LocalDate.now();
        LocalDate data = reserva.getData();

        if (!data.isAfter(hoje)) {
            throw new RegraNegocioException("A reserva deve ser para uma data futura.");
        }

        if (checarAntecedenciaMaxima && data.isAfter(hoje.plusDays(MAX_ANTECEDENCIA_DIAS))) {
            throw new RegraNegocioException(
                    "A reserva deve estar no máximo " + MAX_ANTECEDENCIA_DIAS + " dias à frente.");
        }

        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            throw new RegraNegocioException("Reservas só podem ser feitas de segunda a sexta.");
        }

        LocalTime inicio = reserva.getHoraInicio();
        LocalTime fim = reserva.getHoraFim();

        if (inicio.isBefore(HORA_ABERTURA) || fim.isAfter(HORA_FECHAMENTO)) {
            throw new RegraNegocioException("O laboratório funciona das 07:00 às 23:00.");
        }

        long horas = Duration.between(inicio, fim).toHours();
        int limite = usuario.getPerfil() == Perfil.ALUNO ? HORAS_MAX_ALUNO : HORAS_MAX_PROFESSOR_ADMIN;

        if (horas > limite) {
            throw new RegraNegocioException(
                    "A duração máxima para o perfil " + usuario.getPerfil() + " é de " + limite + " horas.");
        }

        if (reserva.getParticipantes() > laboratorio.getCapacidade()) {
            throw new RegraNegocioException(
                    "O número de participantes deve ir de 1 até " + laboratorio.getCapacidade()
                            + " (capacidade do laboratório).");
        }
    }

    /** 409: nenhuma reserva ativa pode se sobrepor à faixa (terminar às 10h e começar às 10h não conflita). */
    private void exigirSemConflito(Connection conn, Laboratorio laboratorio, Reserva reserva,
            long ignorarId) {
        boolean haConflito = !reservaDAO.listarAtivasSobrepostas(conn, laboratorio.getId(),
                reserva.getData(), reserva.getHoraInicio(), reserva.getHoraFim(), ignorarId).isEmpty();

        if (haConflito) {
            throw new ConflitoHorarioException("Já existe uma reserva ativa nesse horário.");
        }
    }

    /** O dono só cancela até 1 hora antes do início. */
    private boolean passouDoPrazoDeCancelamento(Reserva reserva) {
        LocalDateTime inicio = LocalDateTime.of(reserva.getData(), reserva.getHoraInicio());
        return LocalDateTime.now().isAfter(inicio.minusHours(1));
    }

    /** Responde "este usuário pode cancelar esta reserva agora?" (a JSP só mostra o botão). */
    private boolean podeCancelar(UsuarioSessao usuario, Reserva reserva) {
        if (!reserva.getStatus().isAtiva()) {
            return false;
        }
        if (usuario.isAdmin()) {
            return true;
        }
        return usuario.getId().equals(reserva.getUsuarioId())
                && !passouDoPrazoDeCancelamento(reserva);
    }

    // =====================================================================
    // Acesso ao banco e conversões
    // =====================================================================

    private Laboratorio bloquearLaboratorio(Connection conn, Long laboratorioId) {
        return laboratorioDAO.buscarPorIdParaAtualizar(conn, laboratorioId)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
    }

    private Reserva buscarParaAtualizar(Connection conn, long reservaId) {
        return reservaDAO.buscarPorIdParaAtualizar(conn, reservaId)
                .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));
    }

    private ReservaDTO converter(UsuarioSessao solicitante, Reserva reserva,
            String laboratorioCodigo, String usuarioNome) {
        boolean dono = solicitante.getId().equals(reserva.getUsuarioId());
        boolean ocultar = !solicitante.isAdmin() && !dono;

        return Montador.paraDTO(reserva, laboratorioCodigo, usuarioNome, ocultar,
                podeCancelar(solicitante, reserva));
    }

    /** Converte uma lista buscando uma vez os códigos de laboratório e uma vez cada nome de usuário. */
    private List<ReservaDTO> converterLista(Connection conn, UsuarioSessao solicitante,
            List<Reserva> reservas) {

        Map<Long, String> codigos = new HashMap<>();
        for (Laboratorio lab : laboratorioDAO.listarTodos(conn)) {
            codigos.put(lab.getId(), lab.getCodigo());
        }

        Map<Long, String> nomes = new HashMap<>();
        List<ReservaDTO> dtos = new ArrayList<>();

        for (Reserva r : reservas) {
            String nome = nomes.computeIfAbsent(r.getUsuarioId(),
                    id -> usuarioDAO.buscarPorId(conn, id).map(Usuario::getNome).orElse(null));

            dtos.add(converter(solicitante, r, codigos.get(r.getLaboratorioId()), nome));
        }

        return dtos;
    }

    private Reserva copiar(Reserva original) {
        Reserva copia = new Reserva();
        copia.setLaboratorioId(original.getLaboratorioId());
        copia.setUsuarioId(original.getUsuarioId());
        copia.setData(original.getData());
        copia.setHoraInicio(original.getHoraInicio());
        copia.setHoraFim(original.getHoraFim());
        copia.setParticipantes(original.getParticipantes());
        copia.setFinalidade(original.getFinalidade());
        copia.setStatus(original.getStatus());
        copia.setGrupoRecorrencia(original.getGrupoRecorrencia());
        return copia;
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
