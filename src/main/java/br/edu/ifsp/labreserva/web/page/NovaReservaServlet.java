package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.service.RegraNegocioException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.util.ConexaoFactory;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reservas/nova")
public class NovaReservaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaService();
    private final ReservaValidator validator = new ReservaValidator();
    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        carregarLaboratorios(request);

        request.getRequestDispatcher(
            "/WEB-INF/jsp/nova-reserva.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        Reserva reserva = new Reserva();
        int semanas = 1;

        try {
            String labParam = request.getParameter("laboratorioId");
            if (labParam != null && !labParam.isBlank()) {
                reserva.setLaboratorioId(Long.parseLong(labParam));
            }

            String dataParam = request.getParameter("data");
            if (dataParam != null && !dataParam.isBlank()) {
                reserva.setData(LocalDate.parse(dataParam));
            }

            String inicioParam = request.getParameter("horaInicio");
            if (inicioParam != null && !inicioParam.isBlank()) {
                reserva.setHoraInicio(LocalTime.parse(inicioParam));
            }

            String fimParam = request.getParameter("horaFim");
            if (fimParam != null && !fimParam.isBlank()) {
                reserva.setHoraFim(LocalTime.parse(fimParam));
            }

            String partParam = request.getParameter("participantes");
            if (partParam != null && !partParam.isBlank()) {
                reserva.setParticipantes(Integer.parseInt(partParam));
            }

            reserva.setFinalidade(request.getParameter("finalidade"));

            String semanasParametro = request.getParameter("semanas");
            if (semanasParametro != null && !semanasParametro.isBlank()) {
                semanas = Integer.parseInt(semanasParametro.trim());
            }

        } catch (Exception e) {
            request.setAttribute("erro", "Preencha todos os campos corretamente.");
            request.setAttribute("reserva", reserva);
            carregarLaboratorios(request);

            request.getRequestDispatcher(
                "/WEB-INF/jsp/nova-reserva.jsp"
            ).forward(request, response);
            return;
        }

        HttpSession sessao = request.getSession(false);
        UsuarioSessao usuarioSessao =
            sessao != null ? (UsuarioSessao) sessao.getAttribute("usuario") : null;

        if (usuarioSessao == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (semanas != 1 && usuarioSessao.getPerfil() == Perfil.ALUNO) {
            request.setAttribute(
                "erro", "Somente professores e administradores podem criar reservas recorrentes."
            );
            request.setAttribute("reserva", reserva);
            carregarLaboratorios(request);

            request.getRequestDispatcher(
                "/WEB-INF/jsp/nova-reserva.jsp"
            ).forward(request, response);
            return;
        }

        boolean recorrente = semanas != 1;
        List<String> erros = validator.validar(reserva, usuarioSessao.getPerfil(), recorrente);

        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("reserva", reserva);
            carregarLaboratorios(request);

            request.getRequestDispatcher(
                "/WEB-INF/jsp/nova-reserva.jsp"
            ).forward(request, response);
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setId(usuarioSessao.getId());
        usuario.setNome(usuarioSessao.getNome());
        usuario.setPerfil(usuarioSessao.getPerfil());

        try {
            if (recorrente) {
                reservaService.reservarRecorrente(usuario, reserva, semanas);
                sessao.setAttribute(
                    "mensagem", "Reservas recorrentes criadas com sucesso."
                );
            } else {
                reservaService.reservar(usuario, reserva);
                sessao.setAttribute(
                    "mensagem", "Reserva solicitada com sucesso."
                );
            }

            response.sendRedirect(
                request.getContextPath() + "/minhas-reservas"
            );

        } catch (RegraNegocioException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("reserva", reserva);
            carregarLaboratorios(request);

            request.getRequestDispatcher(
                "/WEB-INF/jsp/nova-reserva.jsp"
            ).forward(request, response);
        }
    }

    private void carregarLaboratorios(HttpServletRequest request)
            throws ServletException {

        try (var conn = ConexaoFactory.obterConexao()) {
            request.setAttribute(
                "laboratorios", laboratorioDAO.listarAtivos(conn)
            );
        } catch (Exception e) {
            throw new ServletException(
                "Erro ao carregar laboratórios.", e
            );
        }
    }
}