package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Página /admin/pendentes (só ADMIN): aprovar ou recusar pedidos dos alunos. */
@WebServlet("/admin/pendentes")
public class PendentesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PaginaUtil.exibirAviso(request);
        mostrar(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSessao admin = PaginaUtil.usuario(request);

        try {
            long id = Long.parseLong(request.getParameter("id"));
            String acao = request.getParameter("acao");

            if ("aprovar".equals(acao)) {
                reservaService.aprovar(admin, id);
                PaginaUtil.avisar(request, "Reserva aprovada.");
            } else if ("recusar".equals(acao)) {
                reservaService.recusar(admin, id);
                PaginaUtil.avisar(request, "Reserva recusada.");
            } else {
                request.setAttribute("erro", "Ação inválida.");
                mostrar(request, response);
                return;
            }

            response.sendRedirect(PaginaUtil.caminho(request, "/admin/pendentes"));

        } catch (NumberFormatException e) {
            request.setAttribute("erro", "Reserva inválida.");
            mostrar(request, response);

        } catch (AplicacaoException e) {
            request.setAttribute("erro", e.getMessage());
            mostrar(request, response);
        }
    }

    private void mostrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("reservas", reservaService.pendentes(PaginaUtil.usuario(request)));
        request.getRequestDispatcher("/WEB-INF/jsp/admin/pendentes.jsp").forward(request, response);
    }
}
