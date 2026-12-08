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

/** Página /minhas-reservas: lista as reservas do usuário e permite cancelar. */
@WebServlet("/minhas-reservas")
public class MinhasReservasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PaginaUtil.exibirAviso(request);
        mostrar(request, response);
    }

    /** Cancelar: sucesso -> redirect (PRG); erro (ex.: fora do prazo) -> volta à lista com a mensagem. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSessao usuario = PaginaUtil.usuario(request);

        try {
            long id = Long.parseLong(request.getParameter("id"));
            reservaService.cancelar(usuario, id);
            PaginaUtil.avisar(request, "Reserva cancelada.");
            response.sendRedirect(PaginaUtil.caminho(request, "/minhas-reservas"));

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
        request.setAttribute("reservas", reservaService.minhasReservas(PaginaUtil.usuario(request)));
        request.getRequestDispatcher("/WEB-INF/jsp/minhas-reservas.jsp").forward(request, response);
    }
}
