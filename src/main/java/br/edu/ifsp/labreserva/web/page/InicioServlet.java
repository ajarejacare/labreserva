package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Endereço raiz ("/"): manda para a agenda (quem não está logado cai no login pelo filtro). */
@WebServlet("")
public class InicioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(PaginaUtil.caminho(request, "/agenda"));
    }
}
