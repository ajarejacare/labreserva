package br.edu.ifsp.labreserva.util;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Entrega conexões JDBC para o resto da aplicação (N02).
 *
 * Dentro do Tomcat a conexão vem do pool que o servidor mantém: o DataSource
 * "jdbc/LabReservaDB" é declarado em META-INF/context.xml e encontrado por JNDI
 * em "java:comp/env/jdbc/LabReservaDB". Não há DriverManager aqui.
 *
 * Fora do Tomcat (programa de linha de comando) não existe JNDI. Nesse caso o
 * programa cria o seu próprio DataSource e entrega para {@link #configurar(DataSource)}
 * antes de chamar qualquer serviço. Veja cli.ImportadorReservas.
 *
 * Quem pega uma conexão aqui é responsável por devolvê-la ao pool com close()
 * (de preferência com try-with-resources) - N03.
 */
public final class ConexaoFactory {

    /** Nome do recurso: "java:comp/env/" + res-ref-name do web.xml. */
    public static final String JNDI_DATASOURCE = "java:comp/env/jdbc/LabReservaDB";

    private static volatile DataSource dataSource;

    private ConexaoFactory() {
    }

    /** Pega uma conexão emprestada do pool. Chame close() para devolver. */
    public static Connection obterConexao() throws SQLException {
        return fonte().getConnection();
    }

    /** Define manualmente o DataSource (usado só fora do Tomcat e em testes). */
    public static void configurar(DataSource fonteDeDados) {
        dataSource = fonteDeDados;
    }

    private static DataSource fonte() throws SQLException {
        DataSource atual = dataSource;

        if (atual == null) {
            synchronized (ConexaoFactory.class) {
                if (dataSource == null) {
                    dataSource = procurarNoJndi();
                }
                atual = dataSource;
            }
        }

        return atual;
    }

    private static DataSource procurarNoJndi() throws SQLException {
        try {
            return (DataSource) new InitialContext().lookup(JNDI_DATASOURCE);
        } catch (NamingException e) {
            throw new SQLException(
                    "DataSource JNDI '" + JNDI_DATASOURCE + "' não encontrado. "
                    + "Confira o META-INF/context.xml e o resource-ref do web.xml.", e);
        }
    }
}
