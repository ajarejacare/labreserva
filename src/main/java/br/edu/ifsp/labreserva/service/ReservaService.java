package br.edu.ifsp.labreserva.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.util.ConexaoFactory;

public class ReservaService {

    private static final LocalTime HORA_ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime HORA_FECHAMENTO = LocalTime.of(23, 0);
    private static final int MAX_ANTECEDENCIA_DIAS = 30;
    private static final int LIMITE_FUTURAS_ALUNO = 2;

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();

    public Reserva reservar(Usuario usuario, Reserva reserva) {
        validarUsuario(usuario);

        try (Connection conn = ConexaoFactory.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                Laboratorio laboratorio = bloquearLaboratorio(conn, reserva.getLaboratorioId());
                validarReserva(usuario, reserva, laboratorio, false);

                boolean haConflito = !reservaDAO.listarAtivasSobrepostas(
                        conn,
                        laboratorio.getId(),
                        reserva.getData(),
                        reserva.getHoraInicio(),
                        reserva.getHoraFim(),
                        0L
                ).isEmpty();

                if (haConflito) {
                    throw new RegraNegocioException("Já existe uma reserva ativa nesse horário.");
                }

                if (usuario.getPerfil() == Perfil.ALUNO) {
                    int futuras = reservaDAO.contarFuturasAtivas(
                            conn,
                            usuario.getId(),
                            LocalDate.now(),
                            LocalTime.now()
                    );

                    if (futuras >= LIMITE_FUTURAS_ALUNO) {
                        throw new RegraNegocioException(
                                "O aluno já possui o limite máximo de 2 reservas futuras ativas."
                        );
                    }

                    reserva.setStatus(StatusReserva.PENDENTE);
                } else {
                    reserva.setStatus(StatusReserva.CONFIRMADA);
                }

                reserva.setUsuarioId(usuario.getId());
                reserva.setGrupoRecorrencia(null);

                Reserva criada = reservaDAO.inserir(conn, reserva);
                conn.commit();
                return criada;

            } catch (RuntimeException e) {
                rollbackSilencioso(conn);
                throw e;
            } catch (SQLException e) {
                rollbackSilencioso(conn);
                throw new RegraNegocioException("Não foi possível concluir a reserva.", e);
            }

        } catch (SQLException e) {
            throw new RegraNegocioException("Não foi possível concluir a reserva.", e);
        }
    }

    public List<Reserva> reservarRecorrente(Usuario usuario, Reserva modelo, int semanas) {
        validarUsuario(usuario);

        if (usuario.getPerfil() == Perfil.ALUNO) {
            throw new RegraNegocioException(
                    "Somente professores e administradores podem criar reservas recorrentes."
            );
        }

        if (semanas < 2 || semanas > 8) {
            throw new RegraNegocioException("A recorrência deve ter entre 2 e 8 semanas.");
        }

        if (modelo == null || modelo.getData() == null) {
            throw new RegraNegocioException("A data inicial da recorrência é obrigatória.");
        }

        List<LocalDate> datas = new ArrayList<>();
        for (int i = 0; i < semanas; i++) {
            datas.add(modelo.getData().plusWeeks(i));
        }

        List<String> falhas = new ArrayList<>();

        try (Connection conn = ConexaoFactory.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                Laboratorio laboratorio = bloquearLaboratorio(conn, modelo.getLaboratorioId());

                for (LocalDate data : datas) {
                    Reserva ocorrencia = copiarReserva(modelo);
                    ocorrencia.setData(data);

                    try {
                        validarReserva(usuario, ocorrencia, laboratorio, true);

                        boolean haConflito = !reservaDAO.listarAtivasSobrepostas(
                                conn,
                                laboratorio.getId(),
                                data,
                                ocorrencia.getHoraInicio(),
                                ocorrencia.getHoraFim(),
                                0L
                        ).isEmpty();

                        if (haConflito) {
                            falhas.add(data + ": horário já ocupado por reserva ativa");
                        }
                    } catch (RegraNegocioException e) {
                        falhas.add(data + ": " + e.getMessage());
                    }
                }

                if (!falhas.isEmpty()) {
                    rollbackSilencioso(conn);
                    throw new RegraNegocioException(
                            "A recorrência não foi criada. Datas com falha: "
                                    + String.join("; ", falhas)
                    );
                }

                String grupo = UUID.randomUUID().toString();
                List<Reserva> criadas = new ArrayList<>();

                for (LocalDate data : datas) {
                    Reserva nova = copiarReserva(modelo);
                    nova.setData(data);
                    nova.setUsuarioId(usuario.getId());
                    nova.setStatus(StatusReserva.CONFIRMADA);
                    nova.setGrupoRecorrencia(grupo);

                    criadas.add(reservaDAO.inserir(conn, nova));
                }

                conn.commit();
                return criadas;

            } catch (RuntimeException e) {
                rollbackSilencioso(conn);
                throw e;
            } catch (SQLException e) {
                rollbackSilencioso(conn);
                throw new RegraNegocioException("Não foi possível criar a reserva recorrente.", e);
            }

        } catch (SQLException e) {
            throw new RegraNegocioException("Não foi possível criar a reserva recorrente.", e);
        }
    }

    public void aprovar(Usuario administrador, long reservaId) {
        validarAdministrador(administrador, "aprovar reservas");

        try (Connection conn = ConexaoFactory.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                Reserva reserva = reservaDAO.buscarPorId(conn, reservaId)
                        .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));

                Laboratorio laboratorio = bloquearLaboratorio(conn, reserva.getLaboratorioId());

                if (reserva.getStatus() != StatusReserva.PENDENTE) {
                    throw new RegraNegocioException(
                            "Somente reservas pendentes podem ser aprovadas."
                    );
                }

                boolean haConflito = !reservaDAO.listarAtivasSobrepostas(
                        conn,
                        laboratorio.getId(),
                        reserva.getData(),
                        reserva.getHoraInicio(),
                        reserva.getHoraFim(),
                        reserva.getId()
                ).isEmpty();

                if (haConflito) {
                    throw new RegraNegocioException(
                            "Não é possível aprovar: o horário entrou em conflito com outra reserva ativa."
                    );
                }

                reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.CONFIRMADA);
                conn.commit();

            } catch (RuntimeException e) {
                rollbackSilencioso(conn);
                throw e;
            } catch (SQLException e) {
                rollbackSilencioso(conn);
                throw new RegraNegocioException("Erro ao aprovar reserva.", e);
            }

        } catch (SQLException e) {
            throw new RegraNegocioException("Erro ao aprovar reserva.", e);
        }
    }

    public void recusar(Usuario administrador, long reservaId) {
        validarAdministrador(administrador, "recusar reservas");

        try (Connection conn = ConexaoFactory.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                Reserva reserva = reservaDAO.buscarPorId(conn, reservaId)
                        .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));

                if (reserva.getStatus() != StatusReserva.PENDENTE) {
                    throw new RegraNegocioException(
                            "Somente reservas pendentes podem ser recusadas."
                    );
                }

                reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.RECUSADA);
                conn.commit();

            } catch (RuntimeException e) {
                rollbackSilencioso(conn);
                throw e;
            } catch (SQLException e) {
                rollbackSilencioso(conn);
                throw new RegraNegocioException("Erro ao recusar reserva.", e);
            }

        } catch (SQLException e) {
            throw new RegraNegocioException("Erro ao recusar reserva.", e);
        }
    }

    public void cancelar(Usuario usuario, long reservaId) {
        validarUsuario(usuario);

        try (Connection conn = ConexaoFactory.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                Reserva reserva = reservaDAO.buscarPorId(conn, reservaId)
                        .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));

                boolean administrador = usuario.getPerfil() == Perfil.ADMIN;
                boolean dono = reserva.getUsuarioId() != null
                        && reserva.getUsuarioId().equals(usuario.getId());

                if (!administrador && !dono) {
                    throw new RegraNegocioException(
                            "Você não pode cancelar a reserva de outra pessoa."
                    );
                }

                if (reserva.getStatus() != StatusReserva.PENDENTE
                        && reserva.getStatus() != StatusReserva.CONFIRMADA) {
                    throw new RegraNegocioException(
                            "Esta reserva não pode mais ser cancelada."
                    );
                }

                LocalDateTime inicio = LocalDateTime.of(
                        reserva.getData(), reserva.getHoraInicio()
                );

                if (!administrador && LocalDateTime.now().isAfter(inicio.minusHours(1))) {
                    throw new RegraNegocioException(
                            "O cancelamento pelo usuário deve ocorrer com pelo menos 1 hora de antecedência."
                    );
                }

                reservaDAO.atualizarStatus(conn, reservaId, StatusReserva.CANCELADA);
                conn.commit();

            } catch (RuntimeException e) {
                rollbackSilencioso(conn);
                throw e;
            } catch (SQLException e) {
                rollbackSilencioso(conn);
                throw new RegraNegocioException("Erro ao cancelar reserva.", e);
            }

        } catch (SQLException e) {
            throw new RegraNegocioException("Erro ao cancelar reserva.", e);
        }
    }

    private Laboratorio bloquearLaboratorio(Connection conn, long laboratorioId) {
        return laboratorioDAO.buscarPorIdParaAtualizar(conn, laboratorioId)
                .orElseThrow(() -> new RegraNegocioException("Laboratório não encontrado."));
    }

    private void validarReserva(
            Usuario usuario, Reserva reserva, Laboratorio laboratorio, boolean recorrente) {

        if (!laboratorio.isAtivo()) {
            throw new RegraNegocioException("O laboratório está inativo.");
        }

        if (reserva == null || reserva.getData() == null) {
            throw new RegraNegocioException("A data da reserva é obrigatória.");
        }

        LocalDate hoje = LocalDate.now();
        if (!reserva.getData().isAfter(hoje)) {
            throw new RegraNegocioException("A reserva deve ser para uma data futura.");
        }

        if (!recorrente && reserva.getData().isAfter(hoje.plusDays(MAX_ANTECEDENCIA_DIAS))) {
            throw new RegraNegocioException(
                    "A reserva deve estar no máximo " + MAX_ANTECEDENCIA_DIAS + " dias à frente."
            );
        }

        DayOfWeek dia = reserva.getData().getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            throw new RegraNegocioException("Reservas só podem ser feitas de segunda a sexta.");
        }

        LocalTime inicio = reserva.getHoraInicio();
        LocalTime fim = reserva.getHoraFim();

        if (inicio == null || fim == null
                || inicio.getMinute() != 0 || inicio.getSecond() != 0
                || fim.getMinute() != 0 || fim.getSecond() != 0
                || inicio.isBefore(HORA_ABERTURA)
                || fim.isAfter(HORA_FECHAMENTO)
                || !fim.isAfter(inicio)) {
            throw new RegraNegocioException(
                    "Horário inválido. Funcionamento: 07:00 às 23:00, em horas cheias, com fim após o início."
            );
        }

        long duracaoHoras = Duration.between(inicio, fim).toHours();
        long limiteHoras = usuario.getPerfil() == Perfil.ALUNO ? 2L : 4L;

        if (duracaoHoras > limiteHoras) {
            throw new RegraNegocioException(
                    "A duração máxima para o perfil " + usuario.getPerfil()
                            + " é de " + limiteHoras + " horas."
            );
        }

        if (reserva.getParticipantes() < 1 || reserva.getParticipantes() > laboratorio.getCapacidade()) {
            throw new RegraNegocioException(
                    "Quantidade de participantes deve estar entre 1 e "
                            + laboratorio.getCapacidade() + "."
            );
        }

        String finalidade = reserva.getFinalidade() != null ? reserva.getFinalidade().trim() : "";
        if (finalidade.length() < 5 || finalidade.length() > 200) {
            throw new RegraNegocioException("A finalidade deve ter entre 5 e 200 caracteres.");
        }
        reserva.setFinalidade(finalidade);
    }

    private Reserva copiarReserva(Reserva original) {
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

    private void validarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() == null || usuario.getPerfil() == null) {
            throw new RegraNegocioException("Usuário não autenticado.");
        }
    }

    private void validarAdministrador(Usuario usuario, String acao) {
        validarUsuario(usuario);
        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new RegraNegocioException("Apenas administradores podem " + acao + ".");
        }
    }

    private void rollbackSilencioso(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}