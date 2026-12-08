package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Consultas agregadas do dashboard (D02).
 *
 * Todos os totais são calculados pelo próprio banco com GROUP BY / SUM / COUNT.
 * O Java só lê o resultado pronto: nenhum laço soma ou conta reservas.
 */
public class DashboardDAO {

    /** Ocupação da semana de um laboratório, em porcentagem. */
    public static class LinhaOcupacao {
        public final String codigo;
        public final String nome;
        public final double percentual;

        public LinhaOcupacao(String codigo, String nome, double percentual) {
            this.codigo = codigo;
            this.nome = nome;
            this.percentual = percentual;
        }
    }

    /** Laboratório com a quantidade de reservas confirmadas. */
    public static class LinhaUso {
        public final String codigo;
        public final String nome;
        public final long total;

        public LinhaUso(String codigo, String nome, long total) {
            this.codigo = codigo;
            this.nome = nome;
            this.total = total;
        }
    }

    /** Hora do dia com mais reservas começando nela. */
    public static class LinhaProcura {
        public final int hora;
        public final long total;

        public LinhaProcura(int hora, long total) {
            this.hora = hora;
            this.total = total;
        }
    }

    /** Quantidade de reservas por status (GROUP BY status). */
    public Map<String, Long> contarPorStatus(Connection conn) {
        String sql = "SELECT status, COUNT(*) AS total FROM reservas GROUP BY status";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            Map<String, Long> totais = new LinkedHashMap<>();
            while (rs.next()) {
                totais.put(rs.getString("status"), rs.getLong("total"));
            }
            return totais;

        } catch (SQLException e) {
            throw new DaoException("Erro ao contar reservas por status", e);
        }
    }

    /**
     * Ocupação da semana por laboratório ativo, em %.
     *
     * horas reservadas (PENDENTE + CONFIRMADA) / horas disponíveis na semana * 100.
     * O LEFT JOIN garante que laboratório sem nenhuma reserva apareça com 0%.
     */
    public List<LinhaOcupacao> ocupacaoSemanal(Connection conn, LocalDate inicio,
            LocalDate fim, int horasDisponiveisNaSemana) {

        String sql = "SELECT l.codigo, l.nome, "
                + "ROUND(COALESCE(SUM(TIME_TO_SEC(TIMEDIFF(r.hora_fim, r.hora_inicio))) / 3600, 0) "
                + "* 100 / ?, 1) AS percentual "
                + "FROM laboratorios l "
                + "LEFT JOIN reservas r ON r.laboratorio_id = l.id "
                + "AND r.data BETWEEN ? AND ? AND r.status IN ('PENDENTE', 'CONFIRMADA') "
                + "WHERE l.ativo = TRUE "
                + "GROUP BY l.id, l.codigo, l.nome "
                + "ORDER BY l.codigo";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, horasDisponiveisNaSemana);
            ps.setObject(2, inicio);
            ps.setObject(3, fim);

            try (ResultSet rs = ps.executeQuery()) {
                List<LinhaOcupacao> linhas = new ArrayList<>();
                while (rs.next()) {
                    linhas.add(new LinhaOcupacao(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getDouble("percentual")));
                }
                return linhas;
            }

        } catch (SQLException e) {
            throw new DaoException("Erro ao calcular a ocupação semanal", e);
        }
    }

    /** Laboratórios com mais reservas confirmadas (do mais usado para o menos usado). */
    public List<LinhaUso> maisUsados(Connection conn, int limite) {
        String sql = "SELECT l.codigo, l.nome, COUNT(*) AS total "
                + "FROM reservas r "
                + "JOIN laboratorios l ON l.id = r.laboratorio_id "
                + "WHERE r.status = 'CONFIRMADA' "
                + "GROUP BY l.id, l.codigo, l.nome "
                + "ORDER BY total DESC, l.codigo "
                + "LIMIT ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                List<LinhaUso> linhas = new ArrayList<>();
                while (rs.next()) {
                    linhas.add(new LinhaUso(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getLong("total")));
                }
                return linhas;
            }

        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar laboratórios mais usados", e);
        }
    }

    /**
     * Horário de maior procura: a hora de início que mais aparece entre as reservas
     * ativas (PENDENTE + CONFIRMADA). Em empate, vence a hora mais cedo.
     */
    public Optional<LinhaProcura> horarioMaiorProcura(Connection conn) {
        String sql = "SELECT HOUR(hora_inicio) AS hora, COUNT(*) AS total "
                + "FROM reservas "
                + "WHERE status IN ('PENDENTE', 'CONFIRMADA') "
                + "GROUP BY HOUR(hora_inicio) "
                + "ORDER BY total DESC, hora "
                + "LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(new LinhaProcura(rs.getInt("hora"), rs.getLong("total")));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar o horário de maior procura", e);
        }
    }
}
