package br.edu.ifsp.labreserva.util;

import java.sql.Connection;
import java.sql.SQLException;

import br.edu.ifsp.labreserva.dao.DaoException;

/**
 * Cuida do ciclo de vida da conexão para os serviços (N03).
 *
 * Em qualquer caminho (sucesso, regra violada, erro de banco) este helper:
 *   1. devolve a conexão ao pool (try-with-resources);
 *   2. desfaz a transação se algo falhou (rollback);
 *   3. restaura o autocommit original antes de devolver a conexão.
 *
 * Assim nenhum serviço precisa repetir try/catch/finally de conexão.
 */
public final class Transacao {

    /** Trabalho que usa a conexão e pode devolver um resultado. */
    @FunctionalInterface
    public interface Trabalho<T> {
        T executar(Connection conn) throws SQLException;
    }

    /** Trabalho que usa a conexão e não devolve nada. */
    @FunctionalInterface
    public interface TrabalhoSemRetorno {
        void executar(Connection conn) throws SQLException;
    }

    private Transacao() {
    }

    /** Igual a {@link #executar(Trabalho)}, para quando não há resultado a devolver. */
    public static void executarSemRetorno(TrabalhoSemRetorno trabalho) {
        executar(conn -> {
            trabalho.executar(conn);
            return null;
        });
    }

    /**
     * Executa tudo numa transação: se o trabalho terminar bem dá commit, se lançar
     * qualquer exceção dá rollback e repassa a exceção.
     */
    public static <T> T executar(Trabalho<T> trabalho) {
        try (Connection conn = ConexaoFactory.obterConexao()) {
            boolean autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                T resultado = trabalho.executar(conn);
                conn.commit();
                return resultado;

            } catch (RuntimeException | Error e) {
                desfazer(conn);
                throw e;

            } catch (SQLException e) {
                desfazer(conn);
                throw new DaoException("Erro de banco de dados", e);

            } finally {
                restaurarAutoCommit(conn, autoCommitOriginal);
            }

        } catch (SQLException e) {
            throw new DaoException("Não foi possível obter ou fechar a conexão", e);
        }
    }

    /** Para consultas: pega a conexão, roda o trabalho e devolve a conexão ao pool. */
    public static <T> T consultar(Trabalho<T> trabalho) {
        try (Connection conn = ConexaoFactory.obterConexao()) {
            return trabalho.executar(conn);
        } catch (SQLException e) {
            throw new DaoException("Erro de banco de dados", e);
        }
    }

    private static void desfazer(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignorada) {
            // Se nem o rollback funcionou, a conexão será descartada pelo pool.
        }
    }

    private static void restaurarAutoCommit(Connection conn, boolean valorOriginal) {
        try {
            conn.setAutoCommit(valorOriginal);
        } catch (SQLException ignorada) {
            // Conexão já quebrada: nada a restaurar.
        }
    }
}
