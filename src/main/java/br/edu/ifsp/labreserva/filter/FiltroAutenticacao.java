
package br.edu.ifsp.labreserva.filter;

import java.io.IOException;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class FiltroAutenticacao implements Filter {

    @Override
    public void doFilter(
            jakarta.servlet.ServletRequest request,
            jakarta.servlet.ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI().substring(
            req.getContextPath().length()
        );

        boolean login = uri.equals("/login")
            || uri.equals("/login/")
            || uri.equals("/logout")
            || uri.equals("/api/auth/login");

        boolean publico = uri.startsWith("/api/publico/");

        if (login || publico) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sessao = req.getSession(false);

        UsuarioSessao usuario = sessao == null
                ? null
                : (UsuarioSessao) sessao.getAttribute("usuario");

        if (usuario == null) {
            if (uri.startsWith("/api/")) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write(
                    "{\"erro\":\"Autenticação necessária.\"}"
                );
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        chain.doFilter(request, response);
    }
}
