
package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.util.ConexaoFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/agenda")
public class AgendaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession sessao = request.getSession(false);
        UsuarioSessao usuario =
            (UsuarioSessao) sessao.getAttribute("usuario");

        try (var conn = ConexaoFactory.obterConexao()) {

            List<Laboratorio> laboratorios =
                laboratorioDAO.listarAtivos(conn);

            request.setAttribute("laboratorios", laboratorios);

            String laboratorioParametro =
                request.getParameter("lab");

            if (laboratorioParametro == null) {
                Cookie[] cookies = request.getCookies();

                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        if ("ultimoLaboratorio".equals(cookie.getName())) {
                            laboratorioParametro = cookie.getValue();
                            break;
                        }
                    }
                }
            }

            Long laboratorioId = null;

            if (laboratorioParametro != null) {
                try {
                    laboratorioId = Long.parseLong(laboratorioParametro);
                } catch (NumberFormatException ignored) {
                    laboratorioId = null;
                }
            }

            if (laboratorioId == null && !laboratorios.isEmpty()) {
                laboratorioId = laboratorios.get(0).getId();
            }

            if (laboratorioId != null) {
                final Long idSelecionado = laboratorioId;

                boolean existe = laboratorios.stream()
                    .anyMatch(l -> l.getId().equals(idSelecionado));

                if (!existe) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                Cookie cookie = new Cookie(
                    "ultimoLaboratorio",
                    laboratorioId.toString()
                );

                cookie.setPath(request.getContextPath().isEmpty()
                    ? "/"
                    : request.getContextPath());

                cookie.setMaxAge(60 * 60 * 24 * 30);
                cookie.setHttpOnly(true);

                response.addCookie(cookie);

                LocalDate hoje = LocalDate.now();
                LocalDate segunda = hoje.minusDays(
                    hoje.getDayOfWeek().getValue() - 1
                );

                String semanaParametro = request.getParameter("semana");

                if (semanaParametro != null) {
                    try {
                        segunda = LocalDate.parse(semanaParametro);
                    } catch (Exception ignored) {
                        // Mantém a semana atual.
                    }
                }

                List<Reserva> reservas = reservaDAO.listarAgenda(
                    conn,
                    laboratorioId,
                    segunda,
                    segunda.plusDays(6)
                );

                request.setAttribute("reservas", reservas);
                request.setAttribute("segunda", segunda);
                request.setAttribute("laboratorioSelecionado", laboratorioId);
            }

            request.setAttribute("usuario", usuario);

            request.getRequestDispatcher(
                "/WEB-INF/jsp/agenda.jsp"
            ).forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                "Erro ao carregar a agenda.", e
            );
        }
    }
}
