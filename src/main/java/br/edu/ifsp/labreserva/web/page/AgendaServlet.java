package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Página /agenda: grade da semana de um laboratório.
 *
 * O último laboratório consultado fica num COOKIE de 30 dias (S05), para a agenda
 * reabrir nele na próxima visita, mesmo depois de sair e entrar de novo.
 */
@WebServlet("/agenda")
public class AgendaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String COOKIE_ULTIMO_LAB = "ultimoLaboratorio";

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();
    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSessao usuario = PaginaUtil.usuario(request);
        PaginaUtil.exibirAviso(request);

        List<LaboratorioDTO> laboratorios = laboratorioService.listarAtivos(usuario);
        request.setAttribute("laboratorios", laboratorios);

        Long laboratorioId = lerLaboratorio(request);

        if (laboratorioId == null && !laboratorios.isEmpty()) {
            laboratorioId = laboratorios.get(0).getId();
        }

        if (laboratorioId != null) {
            final Long escolhido = laboratorioId;

            boolean existe = laboratorios.stream().anyMatch(l -> l.getId().equals(escolhido));
            if (!existe) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            guardarCookie(request, response, laboratorioId);

            LocalDate segunda = GradeAgenda.segundaDaSemana(lerSemana(request));

            List<ReservaDTO> reservas = reservaService.agenda(
                    usuario, laboratorioId, segunda, segunda.plusDays(6));

            request.setAttribute("grade", GradeAgenda.montar(segunda, reservas, laboratorioId,
                    PaginaUtil.caminho(request, "/reservas/nova")));
            request.setAttribute("laboratorioSelecionado", laboratorioId);
            request.setAttribute("semanaAtual", segunda);
            request.setAttribute("semanaAnterior", segunda.minusWeeks(1));
            request.setAttribute("proximaSemana", segunda.plusWeeks(1));
        }

        request.getRequestDispatcher("/WEB-INF/jsp/agenda.jsp").forward(request, response);
    }

    /** Laboratório pedido na URL; se não veio, tenta o do cookie. */
    private Long lerLaboratorio(HttpServletRequest request) {
        String valor = request.getParameter("lab");

        if (valor == null && request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (COOKIE_ULTIMO_LAB.equals(cookie.getName())) {
                    valor = cookie.getValue();
                    break;
                }
            }
        }

        try {
            return valor == null ? null : Long.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate lerSemana(HttpServletRequest request) {
        try {
            String valor = request.getParameter("semana");
            return valor == null ? LocalDate.now() : LocalDate.parse(valor);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    private void guardarCookie(HttpServletRequest request, HttpServletResponse response, Long id) {
        Cookie cookie = new Cookie(COOKIE_ULTIMO_LAB, id.toString());
        cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        cookie.setMaxAge(60 * 60 * 24 * 30);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }
}
