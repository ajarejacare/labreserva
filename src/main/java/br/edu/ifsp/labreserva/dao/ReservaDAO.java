package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

public class ReservaDAO {

    private static final String COLUNAS = "id, laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
            + "participantes, finalidade, status, criada_em, grupo_recorrencia";

    /** Status que ocupam a faixa e aparecem na agenda. */
    private static final String ATIVAS = "status IN ('PENDENTE', 'CONFIRMADA')";

    /** J04: devolve a reserva com o id gerado pelo banco. */
    public Reserva inserir(Connection conn, Reserva r) {
        String sql = "INSERT INTO reservas (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
                + "participantes, finalidade, status, criada_em, grupo_recorrencia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (r.getCriadaEm() == null) {
            r.setCriadaEm(LocalDateTime.now());
        }
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getLaboratorioId());
            ps.setLong(2, r.getUsuarioId());
            ps.setObject(3, r.getData());
            ps.setObject(4, r.getHoraInicio());
            ps.setObject(5, r.getHoraFim());
            ps.setInt(6, r.getParticipantes());
            ps.setString(7, r.getFinalidade());
            ps.setString(8, r.getStatus().name());
            ps.setTimestamp(9, Timestamp.valueOf(r.getCriadaEm()));
            if (r.getGrupoRecorrencia() == null) {
                ps.setNull(10, Types.VARCHAR);
            } else {
                ps.setString(10, r.getGrupoRecorrencia());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setId(keys.getLong(1));
                }
            }
            return r;
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir reserva", e);
        }
    }

    public Optional<Reserva> buscarPorId(Connection conn, long id) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE id = ?";
        List<Reserva> lista = consultar(conn, sql, id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    /**
     * Lê a reserva e trava a linha até o fim da transação (SELECT ... FOR UPDATE).
     * Usado em aprovar, recusar e cancelar: se duas pessoas agirem sobre a mesma
     * reserva ao mesmo tempo, a segunda espera e enxerga o status já atualizado.
     */
    public Optional<Reserva> buscarPorIdParaAtualizar(Connection conn, long id) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE id = ? FOR UPDATE";
        List<Reserva> lista = consultar(conn, sql, id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    /** Altera só o status (aprovar, recusar, cancelar). */
    public void atualizarStatus(Connection conn, long id, StatusReserva novoStatus) {
        String sql = "UPDATE reservas SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, novoStatus.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar status da reserva", e);
        }
    }

    /** J03: agenda de um laboratório em um intervalo de datas (só reservas ativas). */
    public List<Reserva> listarAgenda(Connection conn, long laboratorioId, LocalDate inicio, LocalDate fim) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE laboratorio_id = ? AND data BETWEEN ? AND ? AND "
                + ATIVAS + " ORDER BY data, hora_inicio";
        return consultar(conn, sql, laboratorioId, inicio, fim);
    }

    /** J03: reservas de um usuário, em qualquer status. */
    public List<Reserva> listarPorUsuario(Connection conn, long usuarioId) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE usuario_id = ? ORDER BY data DESC, hora_inicio DESC";
        return consultar(conn, sql, usuarioId);
    }

    /** J03: reservas aguardando aprovação. */
    public List<Reserva> listarPendentes(Connection conn) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE status = 'PENDENTE' ORDER BY data, hora_inicio";
        return consultar(conn, sql);
    }

    /**
     * J03: reservas ativas que se sobrepõem à faixa. Usa < e > estritos:
     * terminar às 10:00 e começar às 10:00 não conflita.
     * Em aprovação, passe o id da própria reserva em ignorarId; em reserva nova, passe 0.
     */
    public List<Reserva> listarAtivasSobrepostas(Connection conn, long laboratorioId, LocalDate data,
            LocalTime horaInicio, LocalTime horaFim, long ignorarId) {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE laboratorio_id = ? AND data = ? AND "
                + ATIVAS + " AND hora_inicio < ? AND hora_fim > ? AND id <> ?";
        return consultar(conn, sql, laboratorioId, data, horaFim, horaInicio, ignorarId);
    }

    /**
     * Listagem com filtros opcionais (qualquer um pode ser null).
     * Usada por GET /api/reservas: o usuário comum vê só as suas (usuarioId preenchido)
     * e o ADMIN vê todas, podendo filtrar por status e laboratório.
     * Os valores sempre entram por "?" - só o texto fixo do SQL é montado aos poucos.
     */
    public List<Reserva> listarPorFiltros(Connection conn, Long usuarioId,
            StatusReserva status, Long laboratorioId) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUNAS + " FROM reservas WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        if (usuarioId != null) {
            sql.append(" AND usuario_id = ?");
            parametros.add(usuarioId);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            parametros.add(status.name());
        }
        if (laboratorioId != null) {
            sql.append(" AND laboratorio_id = ?");
            parametros.add(laboratorioId);
        }
        sql.append(" ORDER BY data DESC, hora_inicio DESC");

        return consultar(conn, sql.toString(), parametros.toArray());
    }

    /** Limite do aluno: reservas ativas que ainda não começaram. */
    public int contarFuturasAtivas(Connection conn, long usuarioId, LocalDate hoje, LocalTime agora) {
        String sql = "SELECT COUNT(*) FROM reservas WHERE usuario_id = ? AND " + ATIVAS
                + " AND (data > ? OR (data = ? AND hora_inicio > ?))";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setObject(2, hoje);
            ps.setObject(3, hoje);
            ps.setObject(4, agora);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao contar reservas futuras", e);
        }
    }

    private List<Reserva> consultar(Connection conn, String sql, Object... parametros) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Reserva> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao consultar reservas", e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getLong("id"));
        r.setLaboratorioId(rs.getLong("laboratorio_id"));
        r.setUsuarioId(rs.getLong("usuario_id"));
        r.setData(rs.getObject("data", LocalDate.class));
        r.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        r.setHoraFim(rs.getObject("hora_fim", LocalTime.class));
        r.setParticipantes(rs.getInt("participantes"));
        r.setFinalidade(rs.getString("finalidade"));
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        r.setCriadaEm(rs.getTimestamp("criada_em").toLocalDateTime());
        r.setGrupoRecorrencia(rs.getString("grupo_recorrencia"));
        return r;
    }
}