
package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.service.CredenciaisInvalidasException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String email = request.getParameter("email");
        String senha = request.getParameter("senha");
        String lembrar = request.getParameter("lembrarEmail");

        try {
            UsuarioSessao usuario = authService.autenticar(email, senha);

            HttpSession sessaoAntiga = request.getSession(false);

            if (sessaoAntiga != null) {
                sessaoAntiga.invalidate();
            }

            HttpSession sessao = request.getSession(true);
            request.changeSessionId();

            sessao.setAttribute("usuario", usuario);

            Cookie cookieEmail = new Cookie(
                "emailLembrado",
                ""
            );

            cookieEmail.setPath(request.getContextPath().isEmpty()
                    ? "/"
                    : request.getContextPath());

            cookieEmail.setHttpOnly(true);

            if ("on".equals(lembrar)) {
                cookieEmail.setValue(email.trim());
                cookieEmail.setMaxAge(60 * 60 * 24 * 30);
            } else {
                cookieEmail.setMaxAge(0);
            }

            response.addCookie(cookieEmail);

            response.sendRedirect(
                request.getContextPath() + "/agenda"
            );

        } catch (CredenciaisInvalidasException e) {
            request.setAttribute(
                "erro", e.getMessage()
            );

            request.getRequestDispatcher(
                "/WEB-INF/jsp/login.jsp"
            ).forward(request, response);
        }
    }
}
