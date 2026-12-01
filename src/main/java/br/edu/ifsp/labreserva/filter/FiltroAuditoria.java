
package br.edu.ifsp.labreserva.filter;

import java.io.IOException;
import java.time.LocalDateTime;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import jakarta.servlet.http.HttpSession;

public class FiltroAuditoria implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        long inicio = System.currentTimeMillis();

        final int[] status = {HttpServletResponse.SC_OK};

        HttpServletResponseWrapper resposta =
            new HttpServletResponseWrapper(resp) {

                @Override
                public void setStatus(int codigo) {
                    status[0] = codigo;
                    super.setStatus(codigo);
                }

                @Override
                public void sendError(int codigo) throws IOException {
                    status[0] = codigo;
                    super.sendError(codigo);
                }

                @Override
                public void sendError(int codigo, String mensagem)
                        throws IOException {
                    status[0] = codigo;
                    super.sendError(codigo, mensagem);
                }

                @Override
                public void sendRedirect(String local)
                        throws IOException {
                    status[0] = HttpServletResponse.SC_FOUND;
                    super.sendRedirect(local);
                }
            };

        try {
            chain.doFilter(request, resposta);
        } finally {
            HttpSession sessao = req.getSession(false);

            UsuarioSessao usuario = sessao == null
                    ? null
                    : (UsuarioSessao) sessao.getAttribute("usuario");

            String identificacao = usuario == null
                    ? "anônimo"
                    : usuario.getNome();

            long duracao = System.currentTimeMillis() - inicio;

            System.out.println(
                LocalDateTime.now()
                + " | usuário=" + identificacao
                + " | método=" + req.getMethod()
                + " | URI=" + req.getRequestURI()
                + " | status=" + status[0]
                + " | duração=" + duracao + "ms"
            );
        }
    }
}
