package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Página /reservas/nova (Page Controller + PRG).
 *
 * - Erro de validação ou regra violada: volta ao formulário por FORWARD, com as
 *   mensagens e os campos preenchidos.
 * - Sucesso: REDIRECT para /minhas-reservas com uma mensagem exibida uma só vez.
 *
 * Este controller só traduz o formulário em objeto e a resposta em página. Quem decide
 * se aluno pode repetir semanalmente, conflito, limites etc. é o ReservaService.
 */
@WebServlet("/reservas/nova")
public class NovaReservaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();
    private final ReservaValidator validator = new ReservaValidator();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // A agenda pode mandar laboratório, data e horas já preenchidos pela URL.
        try {
            Reserva sugestao = lerFormulario(request);
            request.setAttribute("reserva", sugestao);
        } catch (RuntimeException ignorada) {
            // Parâmetros inválidos na URL: abre o formulário vazio.
        }

        mostrarFormulario(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSessao usuario = PaginaUtil.usuario(request);
        Reserva reserva;
        int semanas;

        try {
            reserva = lerFormulario(request);
            semanas = lerSemanas(request);
        } catch (RuntimeException e) {
            request.setAttribute("erro", "Preencha todos os campos corretamente.");
            mostrarFormulario(request, response);
            return;
        }

        List<String> erros = validator.validar(reserva, usuario.getPerfil());
        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("reserva", reserva);
            mostrarFormulario(request, response);
            return;
        }

        try {
            if (semanas > 1) {
                reservaService.reservarRecorrente(usuario, reserva, semanas);
                PaginaUtil.avisar(request, "Reservas recorrentes criadas com sucesso.");
            } else {
                reservaService.reservar(usuario, reserva);
                PaginaUtil.avisar(request, "Reserva solicitada com sucesso.");
            }

            response.sendRedirect(PaginaUtil.caminho(request, "/minhas-reservas"));

        } catch (AplicacaoException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("reserva", reserva);
            mostrarFormulario(request, response);
        }
    }

    private Reserva lerFormulario(HttpServletRequest request) {
        Reserva reserva = new Reserva();

        String lab = request.getParameter("laboratorioId");
        if (lab != null && !lab.isBlank()) {
            reserva.setLaboratorioId(Long.parseLong(lab.trim()));
        }

        String data = request.getParameter("data");
        if (data != null && !data.isBlank()) {
            reserva.setData(LocalDate.parse(data.trim()));
        }

        String inicio = request.getParameter("horaInicio");
        if (inicio != null && !inicio.isBlank()) {
            reserva.setHoraInicio(LocalTime.parse(inicio.trim()));
        }

        String fim = request.getParameter("horaFim");
        if (fim != null && !fim.isBlank()) {
            reserva.setHoraFim(LocalTime.parse(fim.trim()));
        }

        String participantes = request.getParameter("participantes");
        if (participantes != null && !participantes.isBlank()) {
            reserva.setParticipantes(Integer.parseInt(participantes.trim()));
        }

        reserva.setFinalidade(request.getParameter("finalidade"));
        return reserva;
    }

    private int lerSemanas(HttpServletRequest request) {
        String valor = request.getParameter("semanas");
        return valor == null || valor.isBlank() ? 1 : Integer.parseInt(valor.trim());
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("laboratorios",
                laboratorioService.listarAtivos(PaginaUtil.usuario(request)));
        request.getRequestDispatcher("/WEB-INF/jsp/nova-reserva.jsp").forward(request, response);
    }
}
