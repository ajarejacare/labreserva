
package br.edu.ifsp.labreserva.filter;

import java.io.IOException;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class FiltroAutorizacao implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI().substring(
            req.getContextPath().length()
        );

        boolean areaAdmin = uri.startsWith("/admin/")
                || uri.equals("/admin");

        boolean apiAdmin =
                uri.startsWith("/api/dashboard")
                || uri.startsWith("/api/laboratorios/")
                || (uri.equals("/api/laboratorios")
                    && "POST".equalsIgnoreCase(req.getMethod()))
                || uri.contains("/aprovar")
                || uri.contains("/recusar");

        if (!areaAdmin && !apiAdmin) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sessao = req.getSession(false);

        UsuarioSessao usuario = sessao == null
                ? null
                : (UsuarioSessao) sessao.getAttribute("usuario");

        if (usuario == null || usuario.getPerfil() != Perfil.ADMIN) {
            if (uri.startsWith("/api/")) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write(
                    "{\"erro\":\"Acesso negado.\"}"
                );
            } else {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }

        chain.doFilter(request, response);
    }
}
