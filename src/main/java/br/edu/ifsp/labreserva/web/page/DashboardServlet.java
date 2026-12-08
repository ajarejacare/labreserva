package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;

import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.service.DashboardServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Página /admin/dashboard (só ADMIN): o DTO agregado vem pronto do DashboardService. */
@WebServlet("/admin/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardService dashboardService = new DashboardServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("dashboard", dashboardService.montar(PaginaUtil.usuario(request)));
        request.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(request, response);
    }
}
