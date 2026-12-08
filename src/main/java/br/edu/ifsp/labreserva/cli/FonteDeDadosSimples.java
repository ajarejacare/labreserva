package br.edu.ifsp.labreserva.cli;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

import javax.sql.DataSource;

/**
 * DataSource mínimo para o programa de linha de comando (N02).
 *
 * Fora do Tomcat não existe JNDI nem pool do servidor, então o importador cria
 * a conexão sozinho. O DriverManager só aparece aqui, no pacote cli, que nunca
 * roda dentro do Tomcat. Cada getConnection() abre uma conexão nova (o importador
 * é um programa curto, não precisa de pool).
 */
class FonteDeDadosSimples implements DataSource {

    private final String url;
    private final String usuario;
    private final String senha;

    FonteDeDadosSimples(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    @Override
    public Connection getConnection(String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override public PrintWriter getLogWriter() { return null; }
    @Override public void setLogWriter(PrintWriter out) { }
    @Override public void setLoginTimeout(int seconds) { }
    @Override public int getLoginTimeout() { return 0; }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        throw new SQLException("Não é um wrapper de " + iface);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return false;
    }
}
