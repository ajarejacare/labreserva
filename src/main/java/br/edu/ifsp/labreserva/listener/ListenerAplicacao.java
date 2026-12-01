
package br.edu.ifsp.labreserva.listener;

import java.sql.Connection;

import br.edu.ifsp.labreserva.util.ConexaoFactory;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ListenerAplicacao implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        System.out.println("LabReserva iniciando...");

        try (Connection conn = ConexaoFactory.obterConexao()) {
            System.out.println(
                "Conexão com o banco realizada: " + conn.getCatalog()
            );
        } catch (Exception e) {
            System.err.println(
                "Falha ao conectar ao banco: " + e.getMessage()
            );
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        System.out.println("LabReserva encerrado.");
    }
}
