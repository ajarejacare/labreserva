
package br.edu.ifsp.labreserva.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class ListenerSessoes implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent evento) {
        ContadorSessoes.entrou();
        System.out.println(
            "Sessões abertas: " + ContadorSessoes.totalOnline()
        );
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        ContadorSessoes.saiu();
        System.out.println(
            "Sessões abertas: " + ContadorSessoes.totalOnline()
        );
    }
}
